package com.example.weather.app.presentation

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.weather.R

object AppPreferences {
    private const val PREFS = "app_settings"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_TEMP_UNIT = "temp_unit"
    private const val KEY_WIND_UNIT = "wind_unit"

    // Единицы температуры: "celsius" | "fahrenheit"
    fun temperatureUnit(context: Context): String =
        prefs(context).getString(KEY_TEMP_UNIT, "celsius") ?: "celsius"

    fun setTemperatureUnit(context: Context, value: String) =
        prefs(context).edit().putString(KEY_TEMP_UNIT, value).apply()

    // Единицы скорости ветра: "ms" | "mph"
    fun windSpeedUnit(context: Context): String =
        prefs(context).getString(KEY_WIND_UNIT, "ms") ?: "ms"

    fun setWindSpeedUnit(context: Context, value: String) =
        prefs(context).edit().putString(KEY_WIND_UNIT, value).apply()

    // Конвертация значения температуры (в °C, как отдаёт OWM) в выбранную единицу.
    fun formatTemperature(context: Context, celsius: Double): Pair<String, String> {
        return when (temperatureUnit(context)) {
            "fahrenheit" -> String.format("%.1f", celsius * 9.0 / 5.0 + 32.0) to "°F"
            else -> String.format("%.1f", celsius) to "°C"
        }
    }

    // Конвертация скорости ветра (в м/с) в выбранную единицу.
    fun formatWind(context: Context, metersPerSecond: Double): Pair<String, String> {
        return when (windSpeedUnit(context)) {
            "mph" -> String.format("%.1f", metersPerSecond * 2.23694) to context.getString(R.string.app_wind_mph)
            else -> String.format("%.1f", metersPerSecond) to context.getString(R.string.app_wind_ms)
        }
    }

    fun apiLanguage(context: Context): String {
        val saved = prefs(context).getString(KEY_LANGUAGE, null)
        return when (saved ?: java.util.Locale.getDefault().language) {
            "en" -> "en"
            else -> "ru"
        }
    }

    fun apply(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val mode = prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
        prefs.getString(KEY_LANGUAGE, null)?.let { language ->
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
