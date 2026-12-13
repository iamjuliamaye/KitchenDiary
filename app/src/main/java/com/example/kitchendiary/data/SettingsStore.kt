package com.example.kitchendiary.data

import android.content.Context


class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)


    fun readDarkTheme(): Boolean? =
        if (prefs.contains(KEY_DARK_THEME)) prefs.getBoolean(KEY_DARK_THEME, false) else null

    fun saveDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    private companion object {
        const val PREFS_NAME = "kitchen_diary_settings"
        const val KEY_DARK_THEME = "dark_theme"
    }
}