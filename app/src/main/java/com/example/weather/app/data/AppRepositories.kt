package com.example.weather.app.data

import android.content.Context
import com.example.weather.BuildConfig
import com.example.weather.lab11.WeatherDbHelper
import com.example.weather.app.presentation.AppPreferences
import com.example.weather.lab13.OwmResponse
import com.example.weather.lab13.RetrofitClient
import com.example.weather.lab13.ForecastItem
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
            CityWeather(
                city.id,
                body.name.ifBlank { city.name },
                body.main.temp,
                body.weather.firstOrNull()?.description.orEmpty(),
                body.main.humidity,
                body.wind.speed,
                body.weather.firstOrNull()?.icon.orEmpty()
            )
        }
    }

    /** Загружает прогноз на 5 дней и возвращает по одному объекту на день. */
    suspend fun loadForecast(city: AppCity): Result<List<DailyForecast>> = withContext(Dispatchers.IO) {
        loadRawForecast(city).map { intervals -> aggregateDaily(intervals) }
    }

    /** Все 3-часовые интервалы прогноза (сырые данные OWM). */
    suspend fun loadRawForecast(city: AppCity): Result<List<ForecastItem>> = withContext(Dispatchers.IO) {
        if (BuildConfig.OWM_API_KEY.isBlank()) {
            return@withContext Result.failure(IllegalStateException("OWM_API_KEY is not configured"))
        }
        runCatching {
            val language = AppPreferences.apiLanguage(context)
            val response = RetrofitClient.api.getForecast(city.name, BuildConfig.OWM_API_KEY, lang = language).execute()
            if (!response.isSuccessful) error("HTTP ${response.code()}")
            response.body()?.list ?: error("Empty response")
        }
    }

    /** Почасовой (3-часовой) прогноз для одного календарного дня (00:00–24:00 в локальном TZ). */
    suspend fun loadHourly(city: AppCity, dayStartMillis: Long): Result<List<HourlyForecast>> = withContext(Dispatchers.IO) {
        loadRawForecast(city).map { intervals ->
            // Нормализуем dayStartMillis к началу суток в системном часовом поясе.
            val cal = java.util.Calendar.getInstance()
            cal.timeInMillis = dayStartMillis
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val dayStart = cal.timeInMillis
            val dayEnd = dayStart + 24 * 60 * 60 * 1000

            intervals
                .filter { it.dt * 1000 >= dayStart && it.dt * 1000 < dayEnd }
                .map {
                    HourlyForecast(
                        timeMillis = it.dt * 1000,
                        temperature = it.main.temp,
                        humidity = it.main.humidity,
                        windSpeed = it.wind.speed,
                        description = it.weather.firstOrNull()?.description.orEmpty(),
                        icon = it.weather.firstOrNull()?.icon.orEmpty()
                    )
                }
        }
    }

    private fun aggregateDaily(intervals: List<ForecastItem>): List<DailyForecast> =
        intervals
            .groupBy { it.dt_txt.substring(0, 10) }          // "2024-01-15"
            .map { (_, items) ->
                val minT = items.minOf { it.main.temp_min }
                val maxT = items.maxOf { it.main.temp_max }
                val midday = items.minByOrNull { kotlin.math.abs(it.dt - System.currentTimeMillis() / 1000 - 43200) }
                    ?: items.first()
                DailyForecast(
                    dateMillis = items.first().dt * 1000,
                    minTemp = minT,
                    maxTemp = maxT,
                    description = midday.weather.firstOrNull()?.description.orEmpty(),
                    icon = midday.weather.firstOrNull()?.icon.orEmpty()
                )
            }
            .take(5)
}
