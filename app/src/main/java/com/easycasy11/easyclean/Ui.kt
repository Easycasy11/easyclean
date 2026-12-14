package com.easycasy11.easyclean

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.content.res.ColorStateList
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

/** Colours and view helpers, dark (default) and light. */
object Ui {

    fun isDark(c: Context): Boolean = Prefs.dark(c)

    fun bg(c: Context): Int = if (isDark(c)) 0xFF0E1116.toInt() else 0xFFF6F7F9.toInt()
    fun card(c: Context): Int = if (isDark(c)) 0xFF171B22.toInt() else 0xFFFFFFFF.toInt()
    fun edge(c: Context): Int = if (isDark(c)) 0x1FFFFFFF else 0x14000000
    fun text(c: Context): Int = if (isDark(c)) 0xFFF2F5F8.toInt() else 0xFF12161C.toInt()
    fun muted(c: Context): Int = if (isDark(c)) 0xFF97A1B0.toInt() else 0xFF5B6472.toInt()

    val accent = 0xFF3B82F6.toInt()
    val accentDeep = 0xFF1D4ED8.toInt()
    val ok = 0xFF34D399.toInt()
    val warn = 0xFFFBBF24.toInt()
    val danger = 0xFFEF4444.toInt()
    val teal = 0xFF14B8A6.toInt()
    val purple = 0xFF8B5CF6.toInt()

    fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density + 0.5f).toInt()

    fun round(c: Context, color: Int, radiusDp: Int, strokeColor: Int = 0, strokeDp: Int = 0): GradientDrawable {
        val d = GradientDrawable()
        d.shape = GradientDrawable.RECTANGLE
        d.cornerRadius = dp(c, radiusDp).toFloat()
        d.setColor(color)
        if (strokeDp > 0) d.setStroke(dp(c, strokeDp), strokeColor)
        return d
    }

    fun cardBox(c: Context): LinearLayout {
        val box = LinearLayout(c)
        box.orientation = LinearLayout.VERTICAL
        box.background = round(c, card(c), 20, edge(c), 1)
        val p = dp(c, 18)
        box.setPadding(p, p, p, p)
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.bottomMargin = dp(c, 14)
        box.layoutParams = lp
        return box
    }

    fun textView(c: Context, value: String, sizeSp: Float, color: Int, bold: Boolean = false): TextView {
        val tv = TextView(c)
        tv.text = value
        tv.setTextSize(sizeSp)
        tv.setTextColor(color)
        if (bold) tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL))
        tv.setLineSpacing(0f, 1.15f)
        return tv
    }

    fun title(c: Context, value: String): TextView = textView(c, value, 16f, text(c), true)

    fun body(c: Context, value: String): TextView {
        val tv = textView(c, value, 13f, muted(c))
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = dp(c, 8)
        tv.layoutParams = lp
        return tv
    }

    fun pill(c: Context, label: String, filled: Boolean, onClick: () -> Unit): TextView {
        val tv = textView(c, label, 14f, if (filled) Color.WHITE else text(c), true)
        tv.gravity = Gravity.CENTER
        val bg = if (filled) round(c, accent, 24)
        else round(c, if (isDark(c)) 0x22FFFFFF else 0x11000000, 24, if (isDark(c)) 0x33FFFFFF else 0x22000000, 1)
        val pressed = if (filled) round(c, accentDeep, 24)
        else round(c, if (isDark(c)) 0x33FFFFFF else 0x22000000, 24)
        val states = StateListDrawable()
        states.addState(intArrayOf(android.R.attr.state_pressed), pressed)
        states.addState(intArrayOf(), bg)
        tv.background = states
        tv.isClickable = true
        tv.isFocusable = true
        tv.setPadding(dp(c, 18), dp(c, 11), dp(c, 18), dp(c, 11))
        tv.setOnClickListener { onClick() }
        return tv
    }

    fun dangerPill(c: Context, label: String, onClick: () -> Unit): TextView {
        val tv = textView(c, label, 14f, Color.WHITE, true)
        tv.gravity = Gravity.CENTER
        tv.background = round(c, danger, 24)
        tv.isClickable = true
        tv.setPadding(dp(c, 18), dp(c, 11), dp(c, 18), dp(c, 11))
        tv.setOnClickListener { onClick() }
        return tv
    }

    fun toggle(c: Context, checked: Boolean, onChange: (Boolean) -> Unit): Switch {
        val sw = Switch(c)
        sw.isChecked = checked
        sw.buttonTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(accent, if (isDark(c)) 0x44FFFFFF else 0x33000000)
        )
        sw.setOnCheckedChangeListener { _: CompoundButton, value: Boolean -> onChange(value) }
        return sw
    }

    fun row(c: Context): LinearLayout {
        val r = LinearLayout(c)
        r.orientation = LinearLayout.HORIZONTAL
        r.gravity = Gravity.CENTER_VERTICAL
        return r
    }

    fun column(c: Context): LinearLayout {
        val v = LinearLayout(c)
        v.orientation = LinearLayout.VERTICAL
        return v
    }

    fun statusLine(c: Context, value: String, good: Boolean): TextView {
        val tv = textView(c, value, 12.5f, if (good) ok else warn, true)
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(c, 10)
        tv.layoutParams = lp
        return tv
    }

    fun spacer(c: Context, heightDp: Int): View {
        val v = View(c)
        v.layoutParams = LinearLayout.LayoutParams(1, dp(c, heightDp))
        return v
    }

    fun toast(c: Context, message: String) {
        try {
            Toast.makeText(c, message, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun openUrl(c: Context, url: String) {
        try {
            c.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            toast(c, url)
        }
    }

    /** A simple header row with a back arrow and a title. */
    fun headerBar(c: Context, titleText: String, onBack: () -> Unit): LinearLayout {
        val bar = LinearLayout(c)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setPadding(dp(c, 14), dp(c, 14), dp(c, 14), dp(c, 8))
        val back = textView(c, "\u2190", 20f, text(c), true)
        back.setPadding(dp(c, 4), 0, dp(c, 12), 0)
        back.isClickable = true
        back.contentDescription = "back"
        back.setOnClickListener { onBack() }
        bar.addView(back)
        bar.addView(textView(c, titleText, 19f, text(c), true), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        return bar
    }
}
