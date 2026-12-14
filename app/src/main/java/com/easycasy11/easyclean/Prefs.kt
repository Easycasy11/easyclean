package com.easycasy11.easyclean

import android.content.Context

object Prefs {
    private const val FILE = "easyclean"

    private fun p(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun lang(c: Context): String = if (p(c).getString("lang", "ar") == "en") "en" else "ar"

    fun setLang(c: Context, v: String) = p(c).edit().putString("lang", if (v == "en") "en" else "ar").apply()

    fun dark(c: Context): Boolean = p(c).getBoolean("dark", true)

    fun setDark(c: Context, v: Boolean) = p(c).edit().putBoolean("dark", v).apply()

    fun lastScan(c: Context): Long = p(c).getLong("last_scan", 0L)

    fun setLastScan(c: Context, v: Long) = p(c).edit().putLong("last_scan", v).apply()
}
