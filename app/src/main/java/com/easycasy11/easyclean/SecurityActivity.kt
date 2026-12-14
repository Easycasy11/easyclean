package com.easycasy11.easyclean

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/**
 * A limited, honest security review: sideloaded apps, APK files on storage and
 * apps holding many dangerous permissions. No virus signatures, and it says so.
 */
class SecurityActivity : Activity() {

    private lateinit var t: Texts
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        t = textsOf(this)
        build()
        load()
    }

    private fun build() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        root.setBackgroundColor(Ui.bg(this))
        root.addView(Ui.headerBar(this, t.securityTitle) { finish() })
        val scroll = ScrollView(this)
        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        val side = Ui.dp(this, 16)
        content.setPadding(side, Ui.dp(this, 4), side, Ui.dp(this, 28))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun load() {
        content.removeAllViews()
        val intro = Ui.cardBox(this)
        intro.addView(Ui.title(this, t.securityTitle))
        intro.addView(Ui.body(this, t.securityWhat))
        intro.addView(Ui.body(this, t.securityList))
        val warn = Ui.textView(this, t.securityNot, 12.5f, Ui.warn, true)
        val wlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        wlp.topMargin = Ui.dp(this, 12)
        warn.layoutParams = wlp
        intro.addView(warn)
        content.addView(intro)

        val loading = Ui.cardBox(this)
        loading.addView(Ui.textView(this, t.scanning, 15f, Ui.muted(this)))
        content.addView(loading)

        Thread {
            val permRows = try {
                AppScanner.dangerousPermissions(this)
            } catch (e: Exception) {
                emptyList<AppScanner.PermRow>()
            }
            val apks = try {
                if (Access.hasAllFiles(this)) StorageScanner.scan(this).apkFiles else emptyList()
            } catch (e: Exception) {
                emptyList<java.io.File>()
            }
            val report = try {
                AppScanner.security(this, apks, permRows)
            } catch (e: Exception) {
                null
            }
            runOnUiThread {
                content.removeView(loading)
                render(report)
            }
        }.start()
    }

    private fun render(report: AppScanner.SecurityReport?) {
        if (report == null) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.nothingFound))
            content.addView(card)
            return
        }

        val side = Ui.cardBox(this)
        side.addView(Ui.textView(this, "${report.sideloaded.size}", 28f, if (report.sideloaded.isEmpty()) Ui.ok else Ui.warn, true))
        side.addView(Ui.textView(this, t.sideloaded, 14f, Ui.text(this), true))
        for (s in report.sideloaded.take(20)) {
            val row = Ui.row(this)
            val col = Ui.column(this)
            col.addView(Ui.textView(this, s.label, 13.5f, Ui.text(this), false))
            col.addView(Ui.textView(this, s.installer ?: t.unknown, 10.5f, Ui.muted(this)))
            row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val open = Ui.textView(this, t.open, 12f, Ui.accent, true)
            open.isClickable = true
            open.setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + s.pkg)))
                } catch (e: Exception) {
                    // ignore
                }
            }
            row.addView(open)
            val rlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            rlp.topMargin = Ui.dp(this, 12)
            side.addView(row, rlp)
        }
        content.addView(side)

        val apkCard = Ui.cardBox(this)
        apkCard.addView(Ui.textView(this, "${report.apks.size}", 28f, Ui.accent, true))
        apkCard.addView(Ui.textView(this, t.apkFiles, 14f, Ui.text(this), true))
        for (a in report.apks.take(20)) {
            val col = Ui.column(this)
            col.addView(Ui.textView(this, a.file.name, 13.5f, Ui.text(this), false))
            val status = (a.pkg ?: t.unknown) + " · " + (if (a.installed) t.installed else t.notInstalled)
            col.addView(Ui.textView(this, status, 11.5f, if (a.installed) Ui.muted(this) else Ui.warn))
            col.addView(Ui.textView(this, a.file.absolutePath, 10.5f, Ui.muted(this)))
            val rlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            rlp.topMargin = Ui.dp(this, 12)
            apkCard.addView(col, rlp)
        }
        if (report.apks.isEmpty()) apkCard.addView(Ui.body(this, t.nothingFound))
        content.addView(apkCard)

        val heavyCard = Ui.cardBox(this)
        heavyCard.addView(Ui.textView(this, "${report.heavyPerms.size}", 28f, if (report.heavyPerms.isEmpty()) Ui.ok else Ui.warn, true))
        heavyCard.addView(Ui.textView(this, t.manyPerms, 14f, Ui.text(this), true))
        for (p in report.heavyPerms.take(15)) {
            val col = Ui.column(this)
            col.addView(Ui.textView(this, p.label, 13.5f, Ui.text(this), false))
            col.addView(Ui.textView(this, "${p.perms.size} ${t.dangerousPerms} · ${p.perms.joinToString(", ")}", 11f, Ui.muted(this)))
            val rlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            rlp.topMargin = Ui.dp(this, 10)
            heavyCard.addView(col, rlp)
        }
        if (report.heavyPerms.isEmpty()) heavyCard.addView(Ui.body(this, t.nothingFound))
        content.addView(heavyCard)
    }
}
