package com.example.weather.app.presentation

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import com.example.weather.R

class AppSettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_activity_settings)
        title = getString(R.string.app_settings_title)
        findViewById<Button>(R.id.btnSettingsTheme).setOnClickListener { chooseTheme() }
        findViewById<Button>(R.id.btnSettingsLanguage).setOnClickListener { chooseLanguage() }
        findViewById<Button>(R.id.btnSettingsUnits).setOnClickListener { chooseUnits() }
    }
    private fun chooseUnits() {
        val items = arrayOf(
            getString(R.string.app_temp_celsius) + " / " + getString(R.string.app_wind_ms),
            getString(R.string.app_temp_fahrenheit) + " / " + getString(R.string.app_wind_mph)
        )
        AlertDialog.Builder(this).setTitle(R.string.app_units_title).setItems(items) { _, index ->
            if (index == 0) {
                AppPreferences.setTemperatureUnit(this, "celsius")
                AppPreferences.setWindSpeedUnit(this, "ms")
            } else {
                AppPreferences.setTemperatureUnit(this, "fahrenheit")
                AppPreferences.setWindSpeedUnit(this, "mph")
            }
        }.show()
    }
    private fun chooseTheme() {
        val labels = arrayOf(getString(R.string.theme_light), getString(R.string.theme_dark), getString(R.string.theme_system))
        AlertDialog.Builder(this).setTitle(R.string.dialog_choose_theme).setItems(labels) { _, index ->
            val mode = when (index) { 0 -> AppCompatDelegate.MODE_NIGHT_NO; 1 -> AppCompatDelegate.MODE_NIGHT_YES; else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM }
            getSharedPreferences(PREFS, MODE_PRIVATE).edit { putInt(KEY_THEME, mode) }
            AppCompatDelegate.setDefaultNightMode(mode)
        }.show()
    }
    private fun chooseLanguage() {
        val labels = arrayOf("Русский", "English")
        val tags = arrayOf("ru", "en")
        AlertDialog.Builder(this).setTitle(R.string.dialog_choose_language).setItems(labels) { _, index ->
            getSharedPreferences(PREFS, MODE_PRIVATE).edit { putString(KEY_LANGUAGE, tags[index]) }
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags[index]))
        }.show()
    }
    companion object {
        private const val PREFS = "app_settings"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LANGUAGE = "language"
    }
}
