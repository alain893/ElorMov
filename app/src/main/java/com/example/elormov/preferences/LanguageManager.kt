package com.example.elormov.preferences

import android.content.Context
import androidx.core.content.edit

object LanguageManager {
    private const val PREF_NAME = "language_pref"
    private const val KEY_LANG = "lang"

    fun saveLanguage(context: Context, lang: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_LANG, lang) }
    }

    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANG, "es") ?: "es" // Español por defecto
    }
}