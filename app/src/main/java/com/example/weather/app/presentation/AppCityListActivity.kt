package com.example.weather.app.presentation

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weather.R
import com.example.weather.app.data.AppCity
import com.example.weather.app.viewmodel.AppCityListViewModel

class AppCityListActivity : AppCompatActivity() {
    companion object { const val EXTRA_USER_ID = "user_id" }
    private lateinit var viewModel: AppCityListViewModel
    private lateinit var adapter: AppCityAdapter
    private var userId = -1L

    private var savedFontScale = 1f

    override fun attachBaseContext(newBase: android.content.Context) {
        savedFontScale = AppPreferences.fontScale(newBase)
        super.attachBaseContext(AppPreferences.withFontScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_activity_city_list)
        userId = intent.getLongExtra(EXTRA_USER_ID, -1L)
        if (userId < 0) { finish(); return }
        viewModel = ViewModelProvider(this, AppCityListViewModel.Factory(application, userId))[AppCityListViewModel::class.java]
        title = getString(R.string.app_cities_title)
        adapter = AppCityAdapter(::openCity, ::confirmDelete)
        findViewById<RecyclerView>(R.id.rvAppCities).apply { layoutManager = LinearLayoutManager(this@AppCityListActivity); adapter = this@AppCityListActivity.adapter }
        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAppAddCity).setOnClickListener { editCity(null) }
        findViewById<Button>(R.id.btnAppRefresh).setOnClickListener { viewModel.refreshWeather() }
        findViewById<Button>(R.id.btnAppSettings).setOnClickListener { startActivity(Intent(this, AppSettingsActivity::class.java)) }
        viewModel.cities.observe(this) { render() }
        viewModel.weather.observe(this) { render() }
        viewModel.loading.observe(this) { findViewById<ProgressBar>(R.id.progressAppWeather).visibility = if (it) ProgressBar.VISIBLE else ProgressBar.GONE }
        viewModel.message.observe(this) { if (!it.isNullOrBlank()) { Toast.makeText(this, it, Toast.LENGTH_LONG).show(); viewModel.clearMessage() } }
    }

    override fun onResume() {
        super.onResume()
        // Если настройки шрифта изменились пока Activity была в фоне — пересоздать
        if (AppPreferences.fontScale(this) != savedFontScale) {
            recreate()
            return
        }
        if (::viewModel.isInitialized) viewModel.refreshCities(true)
    }
    private fun render() {
        adapter.submit(viewModel.cities.value.orEmpty(), viewModel.weather.value.orEmpty())
        findViewById<TextView>(R.id.tvAppEmpty).visibility = if (viewModel.cities.value.isNullOrEmpty()) View.VISIBLE else View.GONE
    }
    private fun openCity(city: AppCity) {
        startActivity(Intent(this, AppWeatherDetailActivity::class.java).apply {
            putExtra(AppWeatherDetailActivity.EXTRA_CITY_ID, city.id); putExtra(AppWeatherDetailActivity.EXTRA_CITY_NAME, city.name)
            putExtra(AppWeatherDetailActivity.EXTRA_CITY_NOTE, city.note); putExtra(AppWeatherDetailActivity.EXTRA_USER_ID, userId)
        })
    }
    private fun editCity(city: AppCity?) {
        val view = LayoutInflater.from(this).inflate(R.layout.app_dialog_city, null)
        val name = view.findViewById<EditText>(R.id.etAppCityName)
        val note = view.findViewById<EditText>(R.id.etAppCityNote)
        name.setText(city?.name.orEmpty()); note.setText(city?.note.orEmpty())
        AlertDialog.Builder(this).setTitle(if (city == null) R.string.app_add_city_title else R.string.app_edit_city_title).setView(view)
            .setPositiveButton(if (city == null) R.string.btn_add else R.string.lab19_save) { _, _ ->
                if (city == null) viewModel.add(name.text.toString(), note.text.toString()) else viewModel.update(city, name.text.toString(), note.text.toString())
            }.setNegativeButton(R.string.cancel, null).show()
    }
    private fun confirmDelete(city: AppCity) {
        AlertDialog.Builder(this).setTitle(R.string.dialog_delete_title).setMessage(getString(R.string.dialog_delete_message, city.name))
            .setPositiveButton(R.string.yes) { _, _ -> viewModel.delete(city) }.setNegativeButton(R.string.no, null).show()
    }
}
