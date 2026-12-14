package com.easycasy11.easyclean

import android.app.Activity
import android.content.Intent
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/** Battery level plus real foreground usage per app. */
class BatteryActivity : Activity() {

    private lateinit var t: Texts
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        t = textsOf(this)
        build()
        render()
    }

    private fun build() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        root.setBackgroundColor(Ui.bg(this))
        root.addView(Ui.headerBar(this, t.batteryTitle) { finish() })
        val scroll = ScrollView(this)
        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        val side = Ui.dp(this, 16)
        content.setPadding(side, Ui.dp(this, 4), side, Ui.dp(this, 28))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun render() {
        content.removeAllViews()

        val status = Ui.cardBox(this)
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val level = try {
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (e: Exception) {
            -1
        }
        val intent = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val temp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val charging = (intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1) == BatteryManager.BATTERY_STATUS_CHARGING

        status.addView(Ui.textView(this, if (level >= 0) "$level%" else "—", 34f, Ui.accent, true))
        val row = Ui.row(this)
        val col = Ui.column(this)
        col.addView(Ui.textView(this, t.batteryTemp, 13f, Ui.muted(this)))
        col.addView(Ui.textView(this, if (temp > 0) String.format("%.1f °C", temp / 10f) else "—", 15f, Ui.text(this), true))
        row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val col2 = Ui.column(this)
        col2.addView(Ui.textView(this, t.charging, 13f, Ui.muted(this)))
        col2.addView(Ui.textView(this, if (charging) "✓" else "—", 15f, Ui.text(this), true))
        row.addView(col2, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val rlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        rlp.topMargin = Ui.dp(this, 12)
        status.addView(row, rlp)
        status.addView(Ui.body(this, t.batteryNote))
        content.addView(status)

        if (!Access.hasUsage(this)) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.usageAccessNeeded))
            val b = Ui.pill(this, t.usagePermButton, true) {
                try {
                    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                } catch (e: Exception) {
                    Ui.toast(this, t.usagePermButton)
                }
            }
            val blp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            blp.topMargin = Ui.dp(this, 12)
            card.addView(b, blp)
            content.addView(card)
            return
        }

        val rows = AppScanner.usage(this)
        if (rows.isEmpty()) {
            val card = Ui.cardBox(this)
            card.addView(Ui.body(this, t.nothingFound))
            content.addView(card)
            return
        }
        var maxMs = 1L
        for (r in rows) if (r.ms > maxMs) maxMs = r.ms
        for (r in rows) {
            val card = Ui.cardBox(this)
            val row = Ui.row(this)
            val col = Ui.column(this)
            col.addView(Ui.textView(this, r.label, 14.5f, Ui.text(this), true))
            col.addView(Ui.textView(this, "${t.foregroundTime} · ${Fmt.duration(r.ms)}", 12f, Ui.muted(this)))
            row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            card.addView(row)
            val holder = LinearLayout(this)
            holder.background = Ui.round(this, if (Ui.isDark(this)) 0x14FFFFFF else 0x11000000, 6)
            val bar = View(this)
            bar.background = Ui.round(this, if (r.ms > maxMs * 3 / 4) Ui.danger else Ui.warn, 6)
            val ratio = (r.ms.toFloat() / maxMs).coerceIn(0.03f, 1f)
            holder.addView(bar, LinearLayout.LayoutParams(0, Ui.dp(this, 8), ratio))
            val hlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 8))
            hlp.topMargin = Ui.dp(this, 10)
            card.addView(holder, hlp)
            content.addView(card)
        }
    }
}
