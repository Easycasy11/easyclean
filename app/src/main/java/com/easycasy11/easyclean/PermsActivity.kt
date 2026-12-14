package com.easycasy11.easyclean

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/** Which apps actually hold dangerous permissions, read from the system. */
class PermsActivity : Activity() {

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
        root.addView(Ui.headerBar(this, t.permsTitle) { finish() })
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
        val loading = Ui.cardBox(this)
        loading.addView(Ui.textView(this, t.scanning, 15f, Ui.muted(this)))
        content.addView(loading)
        Thread {
            val rows = try {
                AppScanner.dangerousPermissions(this)
            } catch (e: Exception) {
                emptyList<AppScanner.PermRow>()
            }
            runOnUiThread { render(rows) }
        }.start()
    }

    private fun render(rows: List<AppScanner.PermRow>) {
        content.removeAllViews()
        val note = Ui.cardBox(this)
        note.addView(Ui.body(this, t.permsNote))
        content.addView(note)

        if (rows.isEmpty()) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.noDangerous))
            content.addView(card)
            return
        }
        for (r in rows) {
            val card = Ui.cardBox(this)
            card.isClickable = true
            card.setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + r.pkg)))
                } catch (e: Exception) {
                    // ignore
                }
            }
            val row = Ui.row(this)
            val col = Ui.column(this)
            col.addView(Ui.textView(this, r.label, 15f, Ui.text(this), true))
            col.addView(Ui.textView(this, "${r.perms.size} ${t.dangerousPerms}", 12f, if (r.perms.size >= 5) Ui.danger else Ui.muted(this)))
            row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(Ui.textView(this, "\u203A", 20f, Ui.muted(this), true))
            card.addView(row)
            card.addView(Ui.body(this, r.perms.joinToString(" · ")))
            content.addView(card)
        }
    }
}
