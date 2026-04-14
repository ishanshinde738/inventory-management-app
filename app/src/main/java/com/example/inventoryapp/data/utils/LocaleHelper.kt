package com.example.inventoryapp.data.utils

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.*

object LocaleHelper {

    private const val SELECTED_LANGUAGE = "Locale.Helper.Selected.Language"
    private const val DEFAULT_LANGUAGE = "mr" // Default to Marathi

    /**
     * Call this in MainActivity's attachBaseContext to apply saved locale
     */
    fun onAttach(context: Context): Context {
        val lang = getPersistedLanguage(context)
        return setLocale(context, lang)
    }

    /**
     * Get the currently saved language
     * @return Language code ("mr" for Marathi, "en" for English)
     */
    fun getLanguage(context: Context): String {
        return getPersistedLanguage(context)
    }

    /**
     * Set and persist the app locale
     * @param context The application context
     * @param language Language code ("mr" or "en")
     * @return Updated context with new locale
     */
    fun setLocale(context: Context, language: String): Context {
        persist(context, language)
        return updateResources(context, language)
    }

    /**
     * Get the persisted language from SharedPreferences
     */
    private fun getPersistedLanguage(context: Context): String {
        val preferences = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        return preferences.getString(SELECTED_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
    }

    /**
     * Save the language selection to SharedPreferences
     */
    private fun persist(context: Context, language: String) {
        val preferences = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        preferences.edit().putString(SELECTED_LANGUAGE, language).apply()
    }

    /**
     * Update the app's configuration with the new locale
     */
    private fun updateResources(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val resources = context.resources
        val configuration = Configuration(resources.configuration)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // For Android 7.0+ (API 24+)
            configuration.setLocale(locale)
            val localeList = LocaleList(locale)
            LocaleList.setDefault(localeList)
            configuration.setLocales(localeList)
            context.createConfigurationContext(configuration)
        } else {
            // For older Android versions
            @Suppress("DEPRECATION")
            configuration.locale = locale
            @Suppress("DEPRECATION")
            resources.updateConfiguration(configuration, resources.displayMetrics)
            context
        }
    }

    /**
     * Get the display name of the current language
     * @return "मराठी" or "English"
     */
    fun getLanguageDisplayName(context: Context): String {
        return when (getLanguage(context)) {
            "mr" -> "मराठी"
            "en" -> "English"
            else -> "English"
        }
    }

    /**
     * Get the opposite language (for toggle button)
     * @return "en" if current is "mr", or "mr" if current is "en"
     */
    fun getOppositeLanguage(context: Context): String {
        return when (getLanguage(context)) {
            "mr" -> "en"
            else -> "mr"
        }
    }

    /**
     * Get the display name of the opposite language
     * @return "English" if current is Marathi, or "मराठी" if current is English
     */
    fun getOppositeLanguageDisplayName(context: Context): String {
        return when (getLanguage(context)) {
            "mr" -> "English"
            else -> "मराठी"
        }
    }
}