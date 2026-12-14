package com.easycasy11.easyclean

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

/**
 * Everything that comes from the system about apps: foreground usage, dangerous
 * permissions and where each app was installed from. No guessing, no fake scores.
 */
object AppScanner {

    private val KNOWN_STORES = setOf(
        "com.android.vending",
        "com.google.android.feedback",
        "com.amazon.venezia",
        "com.sec.android.app.samsungapps",
        "com.huawei.appmarket",
        "com.xiaomi.mipicks",
        "com.oppo.market",
        "com.heytap.market",
        "com.vivo.appstore",
        "com.transsion.appstore"
    )

    data class UsageRow(val pkg: String, val label: String, val ms: Long)

    data class PermRow(val pkg: String, val label: String, val perms: List<String>)

    data class Sideloaded(val pkg: String, val label: String, val installer: String?)

    data class ApkOnDisk(val file: File, val pkg: String?, val installed: Boolean)

    data class SecurityReport(
        val sideloaded: List<Sideloaded>,
        val apks: List<ApkOnDisk>,
        val heavyPerms: List<PermRow>
    )


    data class CacheRow(val pkg: String, val label: String, val cacheBytes: Long)

    /** Real cache sizes from the system. Reading them needs usage access; clearing them needs root. */
    fun appCaches(context: Context): List<CacheRow> {
        val rows = ArrayList<CacheRow>()
        if (!Access.hasUsage(context)) return rows
        val sm = context.getSystemService(Context.STORAGE_STATS_SERVICE) as? android.app.usage.StorageStatsManager ?: return rows
        val uuid = android.os.storage.StorageManager.UUID_DEFAULT
        try {
            for (info in context.packageManager.getInstalledPackages(0)) {
                val app = info.applicationInfo ?: continue
                if (app.uid < 10000) continue
                try {
                    val stats = sm.queryStatsForUid(uuid, app.uid)
                    val cache = stats.cacheBytes
                    if (cache > 2L * 1024 * 1024) {
                        rows.add(CacheRow(info.packageName, labelOf(context, info.packageName), cache))
                    }
                } catch (e: Exception) {
                    // package moved or stats unavailable
                }
            }
        } catch (e: Exception) {
            // ignore
        }
        rows.sortByDescending { it.cacheBytes }
        return rows
    }

    fun labelOf(context: Context, pkg: String): String {
        return try {
            val pm = context.packageManager
            val info = pm.getApplicationInfo(pkg, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            pkg
        }
    }

    /** Foreground time per app over the last [hours] hours, straight from UsageStats. */
    fun usage(context: Context, hours: Int = 24): List<UsageRow> {
        val result = ArrayList<UsageRow>()
        try {
            val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val start = end - hours * 3600_000L
            val stats = manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end) ?: return result
            val totals = HashMap<String, Long>()
            for (s in stats) {
                if (s.totalTimeInForeground <= 0) continue
                totals[s.packageName] = (totals[s.packageName] ?: 0L) + s.totalTimeInForeground
            }
            for ((pkg, ms) in totals) {
                if (pkg == context.packageName) continue
                result.add(UsageRow(pkg, labelOf(context, pkg), ms))
            }
            result.sortByDescending { it.ms }
        } catch (e: Exception) {
            // no usage access
        }
        return if (result.size > 15) result.subList(0, 15) else result
    }

    /** Dangerous permissions that are actually granted, per app. */
    fun dangerousPermissions(context: Context): List<PermRow> {
        val rows = ArrayList<PermRow>()
        val pm = context.packageManager
        val packages = try {
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        } catch (e: Exception) {
            return rows
        }
        val dangerousCache = HashMap<String, Boolean>()
        for (info in packages) {
            val app = info.applicationInfo ?: continue
            val requested = info.requestedPermissions ?: continue
            val flags = info.requestedPermissionsFlags ?: continue
            val granted = ArrayList<String>()
            for (i in requested.indices) {
                if (i >= flags.size) break
                val isGranted = (flags[i] and android.content.pm.PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                if (!isGranted) continue
                val perm = requested[i]
                val dangerous = dangerousCache.getOrPut(perm) {
                    try {
                        val pi = pm.getPermissionInfo(perm, 0)
                        (pi.protectionLevel and android.content.pm.PermissionInfo.PROTECTION_DANGEROUS) != 0
                    } catch (e: Exception) {
                        false
                    }
                }
                if (dangerous) granted.add(shortName(perm))
            }
            if (granted.isNotEmpty()) {
                rows.add(PermRow(info.packageName, labelOf(context, info.packageName), granted))
            }
        }
        rows.sortByDescending { it.perms.size }
        return rows
    }

    private fun shortName(perm: String): String {
        val idx = perm.lastIndexOf('.')
        return if (idx >= 0) perm.substring(idx + 1) else perm
    }

    fun installerOf(context: Context, pkg: String): String? {
        return try {
            if (Build.VERSION.SDK_INT >= 30) {
                context.packageManager.getInstallSourceInfo(pkg).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(pkg)
            }
        } catch (e: Exception) {
            null
        }
    }

    fun security(context: Context, apkFiles: List<File>, permRows: List<PermRow>): SecurityReport {
        val sideloaded = ArrayList<Sideloaded>()
        val pm = context.packageManager
        try {
            val packages = pm.getInstalledPackages(0)
            for (info in packages) {
                val app = info.applicationInfo ?: continue
                if ((app.flags and ApplicationInfo.FLAG_SYSTEM) != 0) continue
                val installer = installerOf(context, info.packageName)
                val trusted = installer != null && KNOWN_STORES.contains(installer)
                if (!trusted) {
                    sideloaded.add(Sideloaded(info.packageName, labelOf(context, info.packageName), installer))
                }
            }
        } catch (e: Exception) {
            // ignore
        }

        val apks = ArrayList<ApkOnDisk>()
        for (f in apkFiles.take(60)) {
            var pkg: String? = null
            try {
                @Suppress("DEPRECATION")
                val archive = pm.getPackageArchiveInfo(f.absolutePath, 0)
                pkg = archive?.packageName
            } catch (e: Exception) {
                pkg = null
            }
            var installed = false
            if (pkg != null) {
                installed = try {
                    pm.getPackageInfo(pkg, 0)
                    true
                } catch (e: Exception) {
                    false
                }
            }
            apks.add(ApkOnDisk(f, pkg, installed))
        }

        val heavy = permRows.filter { it.perms.size >= 5 }
        sideloaded.sortBy { it.label }
        return SecurityReport(sideloaded, apks, heavy)
    }
}
