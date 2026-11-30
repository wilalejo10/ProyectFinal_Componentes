package com.example.stylesync.data.local

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object AppLocale {
    fun wrap(context: Context, language: String): Context {
        val locale = if (language == "system") {
            context.resources.configuration.locales[0] ?: Locale.getDefault()
        } else {
            Locale.forLanguageTag(language)
        }
        Locale.setDefault(locale)
        if (language == "system") return context

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }
}