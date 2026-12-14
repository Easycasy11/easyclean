package com.easycasy11.easyclean

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView

/** Dashboard: the six checks, the access the app still needs, language, theme, about. */
class MainActivity : Activity() {

    private lateinit var t: Texts

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        t = textsOf(this)
        build()
    }

    override fun onResume() {
        super.onResume()
        t = textsOf(this)
        build()
    }

    private fun build() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        root.setBackgroundColor(Ui.bg(this))
        val side = Ui.dp(this, 16)
        root.setPadding(side, Ui.dp(this, 24), side, Ui.dp(this, 32))

        root.addView(header())
        root.addView(accessCard())

        root.addView(featureCard("feature_clean", t.cleanTitle, t.cleanDesc, Ui.accent) { open(CleanActivity::class.java) })
        root.addView(featureCard("feature_dupes", t.dupesTitle, t.dupesDesc, Ui.purple) { open(DupesActivity::class.java) })
        root.addView(featureCard("feature_types", t.typesTitle, t.typesDesc, Ui.teal) { open(TypesActivity::class.java) })
        root.addView(featureCard("feature_battery", t.batteryTitle, t.batteryDesc, Ui.warn) { open(BatteryActivity::class.java) })
        root.addView(featureCard("feature_perms", t.permsTitle, t.permsDesc, Ui.danger) { open(PermsActivity::class.java) })
        root.addView(featureCard("feature_security", t.securityTitle, t.securityDesc, 0xFF60A5FA.toInt()) { open(SecurityActivity::class.java) })

        root.addView(settingsCard())
        root.addView(aboutCard())

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Ui.bg(this))
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun header(): View {
        val row = Ui.row(this)
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = Ui.dp(this, 18)
        row.layoutParams = lp
        val icon = ImageView(this)
        icon.setImageResource(R.mipmap.ic_launcher)
        val size = Ui.dp(this, 52)
        val iconLp = LinearLayout.LayoutParams(size, size)
        iconLp.marginEnd = Ui.dp(this, 14)
        row.addView(icon, iconLp)
        val col = Ui.column(this)
        col.addView(Ui.textView(this, t.appName, 21f, Ui.text(this), true))
        col.addView(Ui.textView(this, t.tagline, 12.5f, Ui.muted(this)))
        row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private fun accessCard(): View {
        val card = Ui.cardBox(this)
        val files = Access.hasAllFiles(this)
        val usage = Access.hasUsage(this)
        if (files && usage) {
            card.addView(Ui.textView(this, t.noPhysicalButtons, 13f, Ui.ok, true))
            return card
        }
        card.addView(Ui.title(this, t.filesPermTitle))
        card.addView(Ui.body(this, t.filesPermDesc))
        card.addView(Ui.statusLine(this, if (files) t.filesPermGranted else t.filesPermMissing, files))
        if (!files) {
            val b = Ui.pill(this, t.grant, true) { askFiles() }
            val blp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            blp.topMargin = Ui.dp(this, 12)
            b.layoutParams = blp
            b.contentDescription = "grant_files"
            card.addView(b)
        }
        card.addView(Ui.spacer(this, 14))
        card.addView(Ui.title(this, t.usagePermTitle))
        card.addView(Ui.body(this, t.usagePermDesc))
        card.addView(Ui.statusLine(this, if (usage) t.filesPermGranted else t.filesPermMissing, usage))
        if (!usage) {
            val b = Ui.pill(this, t.usagePermButton, false) { askUsage() }
            val blp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            blp.topMargin = Ui.dp(this, 12)
            b.layoutParams = blp
            b.contentDescription = "grant_usage"
            card.addView(b)
        }
        return card
    }

    private fun featureCard(tag: String, titleText: String, desc: String, color: Int, onClick: () -> Unit): View {
        val card = Ui.cardBox(this)
        card.isClickable = true
        card.contentDescription = tag
        val row = Ui.row(this)
        val dot = View(this)
        dot.background = Ui.round(this, color, 10)
        val dotLp = LinearLayout.LayoutParams(Ui.dp(this, 10), Ui.dp(this, 10))
        dotLp.marginEnd = Ui.dp(this, 12)
        row.addView(dot, dotLp)
        row.addView(Ui.textView(this, titleText, 16f, Ui.text(this), true), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(Ui.textView(this, "\u203A", 20f, Ui.muted(this), true))
        card.addView(row)
        card.addView(Ui.body(this, desc))
        card.setOnClickListener { onClick() }
        return card
    }

    private fun settingsCard(): View {
        val card = Ui.cardBox(this)
        card.addView(Ui.title(this, t.settings))

        val langRow = Ui.row(this)
        val langLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        langLp.topMargin = Ui.dp(this, 14)
        langRow.layoutParams = langLp
        langRow.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        val current = Prefs.lang(this)
        val arLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        arLp.marginEnd = Ui.dp(this, 8)
        langRow.addView(Ui.pill(this, t.arabic, current == "ar") {
            Prefs.setLang(this, "ar")
            refresh()
        }, arLp)
        val enLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        enLp.marginStart = Ui.dp(this, 8)
        langRow.addView(Ui.pill(this, t.english, current == "en") {
            Prefs.setLang(this, "en")
            refresh()
        }, enLp)
        card.addView(langRow)

        val themeRow = Ui.row(this)
        val themeLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        themeLp.topMargin = Ui.dp(this, 16)
        themeRow.layoutParams = themeLp
        themeRow.addView(Ui.textView(this, t.darkMode, 14f, Ui.text(this), true), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        themeRow.addView(Ui.toggle(this, Prefs.dark(this)) { on ->
            Prefs.setDark(this, on)
            refresh()
        })
        card.addView(themeRow)
        return card
    }

    private fun aboutCard(): View {
        val card = Ui.cardBox(this)
        card.addView(Ui.title(this, t.aboutTitle))
        card.addView(Ui.body(this, t.aboutDesc))

        val tg = Ui.row(this)
        val tgLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        tgLp.topMargin = Ui.dp(this, 16)
        tg.layoutParams = tgLp
        tg.background = Ui.round(this, if (Ui.isDark(this)) 0x1AFFFFFF else 0x11000000, 16, Ui.edge(this), 1)
        val pad = Ui.dp(this, 14)
        tg.setPadding(pad, pad, pad, pad)
        tg.isClickable = true
        tg.contentDescription = "telegram"
        val col = Ui.column(this)
        col.addView(Ui.textView(this, t.telegramRow, 14f, Ui.text(this), true))
        col.addView(Ui.textView(this, Links.TELEGRAM_LABEL, 12.5f, 0xFF7FB0FF.toInt()))
        tg.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        tg.addView(Ui.textView(this, "\u2197", 18f, Ui.accent, true))
        tg.setOnClickListener { Ui.openUrl(this, Links.TELEGRAM_URL) }
        card.addView(tg)

        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
        val v = Ui.textView(this, "${t.versionLabel} $version", 12f, Ui.muted(this))
        val vlp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        vlp.topMargin = Ui.dp(this, 12)
        v.layoutParams = vlp
        card.addView(v)
        return card
    }

    private fun refresh() {
        window.decorView.post { build() }
    }

    private fun open(cls: Class<*>) {
        startActivity(Intent(this, cls))
    }

    private fun askFiles() {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:$packageName"))
                )
            } else {
                requestPermissions(arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE), 21)
            }
        } catch (e: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            } catch (e2: Exception) {
                Ui.toast(this, t.filesPermMissing)
            }
        }
    }

    private fun askUsage() {
        try {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        } catch (e: Exception) {
            Ui.toast(this, t.usagePermButton)
        }
    }
}
