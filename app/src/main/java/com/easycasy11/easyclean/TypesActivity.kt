package com.easycasy11.easyclean

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/** Groups the files on the phone by kind, with real counts and sizes. */
class TypesActivity : Activity() {

    private lateinit var t: Texts
    private lateinit var content: LinearLayout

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
        root.addView(Ui.headerBar(this, t.typesTitle) { finish() })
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
        val loading = Ui.cardBox(this)
        loading.addView(Ui.textView(this, t.scanning, 15f, Ui.muted(this)))
        content.addView(loading)
        if (!Access.hasAllFiles(this)) {
            content.removeAllViews()
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.scanNeedsAccess))
            content.addView(card)
            return
        }
        Thread {
            val res = try {
                StorageScanner.scan(this)
            } catch (e: Exception) {
                null
            }
            runOnUiThread { render(res) }
        }.start()
    }

    private fun render(res: StorageScanner.Result?) {
        content.removeAllViews()
        if (res == null) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.nothingFound))
            content.addView(card)
            return
        }
        val order = listOf("image", "video", "audio", "doc", "archive", "apk", "other")
        var maxBytes = 1L
        for (key in order) {
            val entry = res.typeCounts[key] ?: continue
            if (entry[1] > maxBytes) maxBytes = entry[1]
        }
        for (key in order) {
            val entry = res.typeCounts[key] ?: continue
            if (entry[0] == 0L) continue
            val card = Ui.cardBox(this)
            val row = Ui.row(this)
            val col = Ui.column(this)
            col.addView(Ui.textView(this, typeLabel(key), 15f, Ui.text(this), true))
            col.addView(Ui.textView(this, "${entry[0]} ${t.items} · ${Fmt.size(entry[1])}", 12.5f, Ui.muted(this)))
            row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            card.addView(row)

            val bar = View(this)
            bar.background = Ui.round(this, colorFor(key), 6)
            val ratio = (entry[1].toFloat() / maxBytes).coerceIn(0.03f, 1f)
            val holder = LinearLayout(this)
            holder.background = Ui.round(this, if (Ui.isDark(this)) 0x14FFFFFF else 0x11000000, 6)
            val barLp = LinearLayout.LayoutParams(0, Ui.dp(this, 8), ratio)
            holder.addView(bar, barLp)
            val holderLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 8))
            holderLp.topMargin = Ui.dp(this, 10)
            card.addView(holder, holderLp)

            val files = res.typeFiles[key] ?: emptyList()
            if (files.isNotEmpty()) {
                card.isClickable = true
                card.setOnClickListener { showFiles(key, files) }
            }
            content.addView(card)
        }
    }

    private fun showFiles(key: String, files: List<java.io.File>) {
        val sorted = files.sortedByDescending { it.length() }.take(12)
        val names = sorted.map { "${it.name}\n${Fmt.size(it.length())}" }.toTypedArray()
        android.app.AlertDialog.Builder(this)
            .setTitle(typeLabel(key))
            .setItems(names) { _, _ -> }
            .setPositiveButton(t.ok, null)
            .show()
    }

    private fun typeLabel(key: String): String = when (key) {
        "image" -> t.typeImage()
        "video" -> t.typeVideo()
        "audio" -> t.typeAudio()
        "doc" -> t.typeDoc()
        "archive" -> t.typeArchive()
        "apk" -> t.typeApk()
        else -> t.typeOther()
    }

    private fun colorFor(key: String): Int = when (key) {
        "image" -> Ui.teal
        "video" -> Ui.purple
        "audio" -> Ui.warn
        "doc" -> Ui.accent
        "archive" -> 0xFFF97316.toInt()
        "apk" -> Ui.danger
        else -> Ui.muted(this)
    }
}
