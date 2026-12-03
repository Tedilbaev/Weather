package com.example.weather.app.presentation

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.weather.R

object AppPreferences {
    private const val PREFS = "app_settings"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_TEMP_UNIT = "temp_unit"
    private const val KEY_WIND_UNIT = "wind_unit"
    private const val KEY_FONT_SIZE = "font_size"

    // --- Единицы температуры ---
    fun temperatureUnit(context: Context): String =
        prefs(context).getString(KEY_TEMP_UNIT, "celsius") ?: "celsius"

    fun setTemperatureUnit(context: Context, value: String) =
        prefs(context).edit().putString(KEY_TEMP_UNIT, value).apply()

    // --- Единицы скорости ветра ---
    fun windSpeedUnit(context: Context): String =
        prefs(context).getString(KEY_WIND_UNIT, "ms") ?: "ms"

    fun setWindSpeedUnit(context: Context, value: String) =
        prefs(context).edit().putString(KEY_WIND_UNIT, value).apply()

    // --- Конвертация температуры ---
    fun formatTemperature(context: Context, celsius: Double): Pair<String, String> {
        return when (temperatureUnit(context)) {
            "fahrenheit" -> String.format("%.1f", celsius * 9.0 / 5.0 + 32.0) to "°F"
            else -> String.format("%.1f", celsius) to "°C"
        }
    }

    // --- Конвертация скорости ветра ---
    fun formatWind(context: Context, metersPerSecond: Double): Pair<String, String> {
        return when (windSpeedUnit(context)) {
            "mph" -> String.format("%.1f", metersPerSecond * 2.23694) to context.getString(R.string.app_wind_mph)
            else -> String.format("%.1f", metersPerSecond) to context.getString(R.string.app_wind_ms)
        }
    }

    // --- Язык API OpenWeather ---
    fun apiLanguage(context: Context): String {
        val saved = prefs(context).getString(KEY_LANGUAGE, null)
        return when (saved ?: java.util.Locale.getDefault().language) {
            "en" -> "en"
            else -> "ru"
        }
    }

    // --- Тема ---
    fun themeMode(context: Context): Int =
        prefs(context).getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    fun setThemeMode(context: Context, mode: Int) =
        prefs(context).edit().putInt(KEY_THEME, mode).apply()

    // --- Язык приложения ---
    fun language(context: Context): String =
        prefs(context).getString(KEY_LANGUAGE, "ru") ?: "ru"

    fun setLanguage(context: Context, tag: String) =
        prefs(context).edit().putString(KEY_LANGUAGE, tag).apply()

    // --- Размер шрифта: 0 = мелкий, 1 = обычный, 2 = крупный ---
    fun fontSize(context: Context): Int =
        prefs(context).getInt(KEY_FONT_SIZE, 1)

    fun setFontSize(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_FONT_SIZE, value).apply()

    fun fontScale(context: Context): Float = when (fontSize(context)) {
        0 -> 0.85f
        2 -> 1.25f
        else -> 1.0f
    }

    // --- Применить тему и язык к контексту ---
    fun apply(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val mode = p.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
        p.getString(KEY_LANGUAGE, null)?.let { language ->
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
        }
    }

    // --- Контекст с применённым масштабом шрифта ---
    fun withFontScale(context: Context): Context {
        val scale = fontScale(context)
        if (scale == 1.0f) return context
        val config = Configuration(context.resources.configuration)
        config.fontScale = scale
        return context.createConfigurationContext(config)
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
