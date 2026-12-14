package com.easycasy11.easyclean

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import java.io.File
import java.util.Locale

/** Formatting helpers. */
object Fmt {
    fun size(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }

    fun duration(ms: Long): String {
        val minutes = ms / 60000
        val h = minutes / 60
        val m = minutes % 60
        return if (h > 0) "$h h $m m" else "$m m"
    }
}

/** Access checks that decide how much the app can honestly do. */
object Access {

    fun hasAllFiles(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= 30) {
            Environment.isExternalStorageManager()
        } else {
            context.checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasUsage(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= 29) {
                appOps.unsafeCheckOpNoThrow(
                    android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    context.packageName
                )
            }
            mode == android.app.AppOpsManager.MODE_ALLOWED
        } catch (e: Exception) {
            false
        }
    }

    fun storageRoots(): List<File> {
        val list = ArrayList<File>()
        try {
            val primary = Environment.getExternalStorageDirectory()
            if (primary != null) list.add(primary)
        } catch (e: Exception) {
            // ignore
        }
        return list
    }
}

/** One scanned file with what we know about it. */
data class FoundFile(
    val file: File,
    val size: Long,
    val category: String
) {
    val name: String get() = file.name
    val path: String get() = file.absolutePath
}

/** A group of files that are byte-identical. */
data class DupeGroup(
    val size: Long,
    val files: List<File>
) {
    val wasted: Long get() = size * (files.size - 1).coerceAtLeast(0)
}
