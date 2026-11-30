package com.example.weather.app.data

import android.content.Context
import com.example.weather.BuildConfig
import com.example.weather.lab11.WeatherDbHelper
import com.example.weather.app.presentation.AppPreferences
import com.example.weather.lab13.OwmResponse
import com.example.weather.lab13.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppAuthRepository(context: Context) : AutoCloseable {
    private val db = WeatherDbHelper(context.applicationContext)

    suspend fun login(login: String, password: String): Long? = withContext(Dispatchers.IO) {
        if (!db.checkUser(login.trim(), password)) return@withContext null
        db.userId(login.trim())
    }

    suspend fun register(login: String, password: String): Long? = withContext(Dispatchers.IO) {
        if (!db.registerUser(login.trim(), password)) return@withContext null
        db.userId(login.trim())
    }

    override fun close() = db.close()
}

class AppCityRepository(context: Context, private val userId: Long) : AutoCloseable {
    private val db = WeatherDbHelper(context.applicationContext)

    suspend fun getCities(): List<AppCity> = withContext(Dispatchers.IO) {
        db.getCitiesForUser(userId).map { AppCity(it.id, it.name, it.description) }
    }

    suspend fun addCity(name: String, note: String) = withContext(Dispatchers.IO) {
        db.addCityForUser(name.trim(), note.trim(), userId)
    }

    suspend fun updateCity(city: AppCity, name: String, note: String) = withContext(Dispatchers.IO) {
        db.updateCityForUser(city.id, name.trim(), note.trim(), userId)
    }

    suspend fun deleteCity(city: AppCity) = withContext(Dispatchers.IO) {
        db.deleteCityForUser(city.id, userId)
    }

    override fun close() = db.close()
}

class AppWeatherRepository(private val context: Context) {
    suspend fun load(city: AppCity): Result<CityWeather> = withContext(Dispatchers.IO) {
        if (BuildConfig.OWM_API_KEY.isBlank()) {
            return@withContext Result.failure(IllegalStateException("OWM_API_KEY is not configured"))
        }
        runCatching {
            val language = AppPreferences.apiLanguage(context)
            val response = RetrofitClient.api.getWeather(city.name, BuildConfig.OWM_API_KEY, lang = language).execute()
            if (!response.isSuccessful) error("HTTP ${response.code()}")
            val body = response.body() ?: error("Empty response")
            CityWeather(city.id, body.name.ifBlank { city.name }, body.main.temp, body.weather.firstOrNull()?.description.orEmpty(), body.main.humidity, body.wind.speed)
        }
    }
}
