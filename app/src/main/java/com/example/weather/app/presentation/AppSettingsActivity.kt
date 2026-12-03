package com.example.weather.app.presentation

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.weather.R
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.slider.Slider

class AppSettingsActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(AppPreferences.withFontScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_activity_settings)
        title = getString(R.string.app_settings_title)

        // --- Тема (toggle вместо диалога) ---
        val themeToggle = findViewById<MaterialButtonToggleGroup>(R.id.toggleTheme)
        themeToggle.check(when (AppPreferences.themeMode(this)) {
            AppCompatDelegate.MODE_NIGHT_NO -> R.id.btnThemeLight
            AppCompatDelegate.MODE_NIGHT_YES -> R.id.btnThemeDark
            else -> R.id.btnThemeSystem
        })
        themeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val mode = when (checkedId) {
                R.id.btnThemeLight -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.btnThemeDark -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppPreferences.setThemeMode(this, mode)
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        // --- Язык (toggle вместо диалога) ---
        val langToggle = findViewById<MaterialButtonToggleGroup>(R.id.toggleLanguage)
        langToggle.check(if (AppPreferences.language(this) == "en") R.id.btnLangEn else R.id.btnLangRu)
        langToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val tag = if (checkedId == R.id.btnLangEn) "en" else "ru"
            AppPreferences.setLanguage(this, tag)
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }

        // --- Единицы измерения (toggle вместо диалога) ---
        val unitsToggle = findViewById<MaterialButtonToggleGroup>(R.id.toggleUnits)
        unitsToggle.check(
            if (AppPreferences.temperatureUnit(this) == "fahrenheit") R.id.btnUnitsImperial
            else R.id.btnUnitsMetric
        )
        unitsToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            if (checkedId == R.id.btnUnitsImperial) {
                AppPreferences.setTemperatureUnit(this, "fahrenheit")
                AppPreferences.setWindSpeedUnit(this, "mph")
            } else {
                AppPreferences.setTemperatureUnit(this, "celsius")
                AppPreferences.setWindSpeedUnit(this, "ms")
            }
        }

        // --- Размер шрифта (slider) ---
        val slider = findViewById<Slider>(R.id.sliderFontSize)
        val valueLabel = findViewById<TextView>(R.id.tvFontSizeValue)
        val currentSize = AppPreferences.fontSize(this)
        slider.value = currentSize.toFloat()
        valueLabel.text = sizeLabel(currentSize)

        slider.addOnChangeListener { _, value, _ ->
            val size = value.toInt()
            AppPreferences.setFontSize(this, size)
            valueLabel.text = sizeLabel(size)
        }
        slider.addOnSliderTouchListener(object : Slider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: Slider) {}
            override fun onStopTrackingTouch(slider: Slider) {
                recreate()
            }
        })
    }

    private fun sizeLabel(size: Int): String = when (size) {
        0 -> getString(R.string.app_font_small)
        2 -> getString(R.string.app_font_large)
        else -> getString(R.string.app_font_normal)
    }
}
