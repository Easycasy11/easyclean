package com.easycasy11.easyclean

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import java.io.File

/** Byte-identical files, with a review step before anything is deleted. */
class DupesActivity : Activity() {

    private lateinit var t: Texts
    private lateinit var content: LinearLayout
    private var groups: List<DupeGroup> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        t = textsOf(this)
        build()
        scan()
    }

    private fun build() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        root.setBackgroundColor(Ui.bg(this))
        root.addView(Ui.headerBar(this, t.dupesTitle) { finish() })
        val scroll = ScrollView(this)
        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        val side = Ui.dp(this, 16)
        content.setPadding(side, Ui.dp(this, 4), side, Ui.dp(this, 28))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun scan() {
        content.removeAllViews()
        val card = Ui.cardBox(this)
        card.addView(Ui.textView(this, t.scanning, 15f, Ui.muted(this)))
        content.addView(card)
        if (!Access.hasAllFiles(this)) {
            content.removeAllViews()
            val c = Ui.cardBox(this)
            c.addView(Ui.body(this, t.scanNeedsAccess))
            content.addView(c)
            return
        }
        Thread {
            val found = try {
                val res = StorageScanner.scan(this)
                DupeScanner.scan(res.allFiles)
            } catch (e: Exception) {
                emptyList<DupeGroup>()
            }
            runOnUiThread { render(found) }
        }.start()
    }

    private fun render(found: List<DupeGroup>) {
        groups = found
        content.removeAllViews()
        if (found.isEmpty()) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.nothingFound))
            card.addView(Ui.body(this, t.dupesNote))
            content.addView(card)
            val again = Ui.pill(this, t.scanAgain, false) { scan() }
            content.addView(again)
            return
        }
        val wasted = found.sumOf { it.wasted }
        val summary = Ui.cardBox(this)
        summary.addView(Ui.textView(this, Fmt.size(wasted), 30f, Ui.accent, true))
        summary.addView(Ui.body(this, "${found.size} ${t.dupesGroups} · ${t.wasted}"))
        summary.addView(Ui.body(this, t.dupesNote))
        content.addView(summary)

        for ((index, group) in found.withIndex()) {
            val card = Ui.cardBox(this)
            card.addView(Ui.textView(this, "${group.files.size} × ${Fmt.size(group.size)}", 15f, Ui.text(this), true))
            for (f in group.files) {
                val row = Ui.column(this)
                row.addView(Ui.textView(this, f.name, 13f, Ui.text(this), false))
                row.addView(Ui.textView(this, f.absolutePath, 10.5f, Ui.muted(this)))
                val rlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                rlp.topMargin = Ui.dp(this, 8)
                card.addView(row, rlp)
            }
            val btn = Ui.dangerPill(this, t.keepOne) { confirmGroup(index) }
            val blp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            blp.topMargin = Ui.dp(this, 12)
            card.addView(btn, blp)
            content.addView(card)
        }
    }

    private fun confirmGroup(index: Int) {
        val group = groups.getOrNull(index) ?: return
        val keep = group.files.first()
        val remove = group.files.drop(1)
        AlertDialog.Builder(this)
            .setTitle(t.deleteAskTitle)
            .setMessage("${t.keepOne}\n${remove.size} ${t.items} · ${Fmt.size(group.wasted)}\n\n${keep.absolutePath}")
            .setPositiveButton(t.delete) { _, _ -> deleteFiles(remove) }
            .setNegativeButton(t.cancel, null)
            .show()
    }

    private fun deleteFiles(files: List<File>) {
        Thread {
            var ok = 0
            var failed = 0
            for (f in files) {
                try {
                    if (f.delete()) ok++ else failed++
                } catch (e: Exception) {
                    failed++
                }
            }
            runOnUiThread {
                Ui.toast(this, "${t.deleted}: $ok" + if (failed > 0) " · ${t.failedCount}: $failed" else "")
                scan()
            }
        }.start()
    }
}
