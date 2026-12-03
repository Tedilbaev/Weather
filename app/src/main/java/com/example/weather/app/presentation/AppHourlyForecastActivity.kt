package com.example.weather.app.presentation

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weather.R
import com.example.weather.app.data.AppCity
import com.example.weather.app.viewmodel.AppHourlyViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppHourlyForecastActivity : AppCompatActivity() {
    private val viewModel: AppHourlyViewModel by viewModels()

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(AppPreferences.withFontScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_activity_hourly_forecast)

        val city = AppCity(
            name = intent.getStringExtra(EXTRA_CITY_NAME).orEmpty(),
            note = ""
        )
        val dayStart = intent.getLongExtra(EXTRA_DAY_START, 0L)
        title = getString(R.string.app_hourly_title)
        findViewById<TextView>(R.id.tvHourlyCity).text = city.name
        findViewById<TextView>(R.id.tvHourlyDate).text =
            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(dayStart))

        val adapter = AppHourlyForecastAdapter()
        findViewById<RecyclerView>(R.id.rvHourlyForecast).apply {
            layoutManager = LinearLayoutManager(this@AppHourlyForecastActivity)
            this.adapter = adapter
        }
        viewModel.hours.observe(this) {
            adapter.submit(it)
            findViewById<TextView>(R.id.tvHourlyEmpty).visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.loading.observe(this) {
            findViewById<ProgressBar>(R.id.progressHourly).visibility = if (it) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(this) { error ->
            error?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show(); viewModel.clearError() }
        }
        viewModel.load(city, dayStart)
    }

    companion object {
        const val EXTRA_CITY_NAME = "city_name"
        const val EXTRA_DAY_START = "day_start"
    }
}
