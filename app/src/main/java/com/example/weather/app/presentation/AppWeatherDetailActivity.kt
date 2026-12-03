package com.example.weather.app.presentation

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.weather.R
import com.example.weather.app.data.AppCity
import com.example.weather.app.data.AppCityRepository
import com.example.weather.app.viewmodel.AppWeatherDetailViewModel
import kotlinx.coroutines.launch

class AppWeatherDetailActivity : AppCompatActivity() {
    private val viewModel: AppWeatherDetailViewModel by viewModels()
    private lateinit var city: AppCity
    private var userId = -1L

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(AppPreferences.withFontScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_activity_weather_detail)
        city = AppCity(intent.getLongExtra(EXTRA_CITY_ID, 0), intent.getStringExtra(EXTRA_CITY_NAME).orEmpty(), intent.getStringExtra(EXTRA_CITY_NOTE).orEmpty())
        userId = intent.getLongExtra(EXTRA_USER_ID, -1L)
        title = getString(R.string.app_details_title)
        findViewById<TextView>(R.id.tvAppDetailCity).text = city.name
        findViewById<TextView>(R.id.tvAppDetailNote).apply { text = city.note; visibility = if (city.note.isBlank()) TextView.GONE else TextView.VISIBLE }
        findViewById<Button>(R.id.btnAppUpdateWeather).setOnClickListener { viewModel.load(city) }
        findViewById<Button>(R.id.btnAppEditCity).setOnClickListener { showEdit() }
        findViewById<Button>(R.id.btnAppCityMap).setOnClickListener {
            startActivity(Intent(this, com.example.weather.lab16.MapActivity::class.java).putExtra(com.example.weather.lab16.MapActivity.EXTRA_CITY_NAME, city.name))
        }
        viewModel.loading.observe(this) { findViewById<ProgressBar>(R.id.progressAppDetail).visibility = if (it) ProgressBar.VISIBLE else ProgressBar.GONE }
        val forecastAdapter = AppForecastAdapter { day ->
            startActivity(Intent(this, AppHourlyForecastActivity::class.java).apply {
                putExtra(AppHourlyForecastActivity.EXTRA_CITY_NAME, city.name)
                putExtra(AppHourlyForecastActivity.EXTRA_DAY_START, day.dateMillis)
            })
        }
        val forecastList = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvAppForecast)
        forecastList.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        forecastList.adapter = forecastAdapter
        viewModel.forecast.observe(this) { forecastAdapter.submit(it) }
        viewModel.weather.observe(this) { weather ->
            findViewById<TextView>(R.id.tvAppDetailResult).text = weather?.let {
                val (tempValue, tempUnit) = AppPreferences.formatTemperature(this, it.temperature)
                val (windValue, windUnit) = AppPreferences.formatWind(this, it.windSpeed)
                val icon = weatherIcon(it.icon)
                getString(R.string.app_weather_details, icon, tempValue, tempUnit, it.description, it.humidity, windValue, windUnit)
            } ?: getString(R.string.app_weather_not_loaded)
            if (weather == null && viewModel.loading.value == false) Toast.makeText(this, R.string.lab14_network_error, Toast.LENGTH_SHORT).show()
        }
        viewModel.load(city)
    }

    private fun weatherIcon(code: String): String = when {
        code.startsWith("01") -> "☀️"
        code.startsWith("02") -> "🌤️"
        code.startsWith("03") || code.startsWith("04") -> "☁️"
        code.startsWith("09") || code.startsWith("10") -> "🌧️"
        code.startsWith("11") -> "⛈️"
        code.startsWith("13") -> "❄️"
        code.startsWith("50") -> "🌫️"
        else -> "🌡️"
    }
    private fun showEdit() {
        val content = LayoutInflater.from(this).inflate(R.layout.app_dialog_city, null)
        val name = content.findViewById<EditText>(R.id.etAppCityName)
        val note = content.findViewById<EditText>(R.id.etAppCityNote)
        name.setText(city.name); note.setText(city.note)
        AlertDialog.Builder(this).setTitle(R.string.app_edit_city_title).setView(content)
            .setPositiveButton(R.string.lab19_save) { _, _ ->
                lifecycleScope.launch {
                    if (userId >= 0) AppCityRepository(this@AppWeatherDetailActivity, userId).use { it.updateCity(city, name.text.toString(), note.text.toString()) }
                    finish()
                }
            }.setNegativeButton(R.string.cancel, null).show()
    }
    companion object {
        const val EXTRA_CITY_ID = "city_id"
        const val EXTRA_CITY_NAME = "city_name"
        const val EXTRA_CITY_NOTE = "city_note"
        const val EXTRA_USER_ID = "user_id"
    }
}
