package com.easycasy11.easyclean

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView

/** Finds junk and the biggest files, then deletes what the user confirms. */
class CleanActivity : Activity() {

    private lateinit var t: Texts
    private lateinit var content: LinearLayout
    private var result: StorageScanner.Result? = null
    private val checked = HashMap<String, CheckBox>()
    private var includeEmptyDirs = true
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        t = textsOf(this)
        build()
        startScan()
    }

    private fun build() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        root.setBackgroundColor(Ui.bg(this))
        root.addView(Ui.headerBar(this, t.cleanTitle) { finish() })

        val scroll = ScrollView(this)
        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        val side = Ui.dp(this, 16)
        content.setPadding(side, Ui.dp(this, 4), side, Ui.dp(this, 28))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun startScan() {
        if (!Access.hasAllFiles(this)) {
            content.removeAllViews()
            val card = Ui.cardBox(this)
            card.addView(Ui.title(this, t.filesPermTitle))
            card.addView(Ui.body(this, t.filesPermDesc))
            val b = Ui.pill(this, t.grant, true) {
                try {
                    startActivity(
                        Intent(
                            android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            android.net.Uri.parse("package:$packageName")
                        )
                    )
                } catch (e: Exception) {
                    Ui.toast(this, t.scanNeedsAccess)
                }
            }
            card.addView(b)
            content.addView(card)
            return
        }
        busy = true
        content.removeAllViews()
        val card = Ui.cardBox(this)
        card.addView(Ui.textView(this, t.scanning, 15f, Ui.muted(this)))
        content.addView(card)

        Thread {
            val res = try {
                StorageScanner.scan(this) { count ->
                    runOnUiThread {
                        if (busy) {
                            val tv = (card.getChildAt(0) as? android.widget.TextView)
                            tv?.text = t.scanning + " " + count
                        }
                    }
                }
            } catch (e: Exception) {
                null
            }
            runOnUiThread {
                busy = false
                result = res
                render()
            }
        }.start()
    }

    private fun render() {
        content.removeAllViews()
        checked.clear()
        val res = result
        if (res == null) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.nothingFound))
            content.addView(card)
            return
        }

        val summary = Ui.cardBox(this)
        summary.addView(Ui.textView(this, Fmt.size(res.junkBytes), 30f, Ui.accent, true))
        summary.addView(Ui.body(this, "${res.junkFiles} ${t.items} · ${res.scannedFiles} ${t.items} ${t.scanAgain}"))
        summary.addView(Ui.body(this, t.cleanSafeNote))
        content.addView(summary)

        for (junk in res.junk) {
            val card = Ui.cardBox(this)
            val row = Ui.row(this)
            val cb = CheckBox(this)
            cb.isChecked = true
            cb.buttonTintList = android.content.res.ColorStateList.valueOf(Ui.accent)
            checked[junk.key] = cb
            row.addView(cb)
            val col = Ui.column(this)
            col.addView(Ui.textView(this, labelFor(junk.key), 15f, Ui.text(this), true))
            col.addView(Ui.textView(this, "${junk.files.size} ${t.items} · ${Fmt.size(junk.size)}", 12.5f, Ui.muted(this)))
            row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            card.addView(row)
            content.addView(card)
        }

        if (res.emptyDirs.isNotEmpty()) {
            val card = Ui.cardBox(this)
            val row = Ui.row(this)
            val cb = CheckBox(this)
            cb.isChecked = true
            cb.buttonTintList = android.content.res.ColorStateList.valueOf(Ui.accent)
            cb.setOnCheckedChangeListener { _, isChecked -> includeEmptyDirs = isChecked }
            row.addView(cb)
            val col = Ui.column(this)
            col.addView(Ui.textView(this, t.junkEmptyDirs, 15f, Ui.text(this), true))
            col.addView(Ui.textView(this, "${res.emptyDirs.size} ${t.items}", 12.5f, Ui.muted(this)))
            row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            card.addView(row)
            content.addView(card)
        }

        if (res.junk.isEmpty() && res.emptyDirs.isEmpty()) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.nothingFound))
            content.addView(card)
        }

        val deleteBtn = Ui.dangerPill(this, t.deleteSelected) { confirmDelete() }
        deleteBtn.contentDescription = "delete_junk"
        val dlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        dlp.bottomMargin = Ui.dp(this, 18)
        content.addView(deleteBtn, dlp)

        // biggest files
        if (res.largest.isNotEmpty()) {
            val card = Ui.cardBox(this)
            card.addView(Ui.title(this, t.largestFiles))
            for (f in res.largest.take(10)) {
                val row = Ui.row(this)
                val col = Ui.column(this)
                col.addView(Ui.textView(this, f.name, 13.5f, Ui.text(this), false))
                col.addView(Ui.textView(this, f.path, 10.5f, Ui.muted(this)))
                row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(Ui.textView(this, Fmt.size(f.size), 13f, Ui.accent, true))
                val rlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                rlp.topMargin = Ui.dp(this, 12)
                card.addView(row, rlp)
            }
            content.addView(card)
        }

        // app caches (read only, honest)
        val caches = AppScanner.appCaches(this)
        if (caches.isNotEmpty()) {
            val card = Ui.cardBox(this)
            card.addView(Ui.title(this, t.appCaches))
            card.addView(Ui.body(this, t.appCachesNote))
            for (c in caches.take(8)) {
                val row = Ui.row(this)
                val col = Ui.column(this)
                col.addView(Ui.textView(this, c.label, 13.5f, Ui.text(this), false))
                col.addView(Ui.textView(this, c.pkg, 10.5f, Ui.muted(this)))
                row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(Ui.textView(this, Fmt.size(c.cacheBytes), 13f, Ui.warn, true))
                val open = Ui.textView(this, t.open, 12f, Ui.accent, true)
                open.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 4), 0)
                open.isClickable = true
                open.setOnClickListener {
                    try {
                        startActivity(
                            Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + c.pkg))
                        )
                    } catch (e: Exception) {
                        // ignore
                    }
                }
                row.addView(open)
                val rlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                rlp.topMargin = Ui.dp(this, 12)
                card.addView(row, rlp)
            }
            content.addView(card)
        }

        val again = Ui.pill(this, t.scanAgain, false) { startScan() }
        val alp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        alp.bottomMargin = Ui.dp(this, 10)
        content.addView(again, alp)
    }

    private fun labelFor(key: String): String = when (key) {
        "temp" -> t.junkTemp
        "thumb" -> t.junkThumbs
        "empty" -> t.junkEmpty
        "oldapk" -> t.junkOldApk
        else -> key
    }

    private fun confirmDelete() {
        val res = result ?: return
        val files = ArrayList<java.io.File>()
        for ((key, cb) in checked) {
            if (!cb.isChecked) continue
            res.junk.firstOrNull { it.key == key }?.let { files.addAll(it.files) }
        }
        val dirs = if (includeEmptyDirs) res.emptyDirs else emptyList()
        if (files.isEmpty() && dirs.isEmpty()) {
            Ui.toast(this, t.nothingFound)
            return
        }
        val totalBytes = files.sumOf { it.length() }
        AlertDialog.Builder(this)
            .setTitle(t.deleteAskTitle)
            .setMessage("${files.size} ${t.items} · ${Fmt.size(totalBytes)}" + if (dirs.isNotEmpty()) "\n${dirs.size} ${t.junkEmptyDirs}" else "")
            .setPositiveButton(t.delete) { _, _ -> doDelete(files, dirs) }
            .setNegativeButton(t.cancel, null)
            .show()
    }

    private fun doDelete(files: List<java.io.File>, dirs: List<java.io.File>) {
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
            for (d in dirs) {
                try {
                    if (d.delete()) ok++ else failed++
                } catch (e: Exception) {
                    failed++
                }
            }
            runOnUiThread {
                val msg = "${t.deleted}: $ok" + if (failed > 0) " · ${t.failedCount}: $failed" else ""
                Ui.toast(this, msg)
                startScan()
            }
        }.start()
    }
}
