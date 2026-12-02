package com.example.weather.app.data

data class AppCity(val id: Long = 0, val name: String, val note: String = "")

data class CityWeather(
    val cityId: Long,
    val cityName: String,
    val temperature: Double,
    val description: String,
    val humidity: Int,
    val windSpeed: Double,
    val icon: String = ""
)

/** Сводный прогноз на день, агрегированный из 3-часовых интервалов OWM. */
data class DailyForecast(
    val dateMillis: Long,
    val minTemp: Double,
    val maxTemp: Double,
    val description: String,
    val icon: String
)

/** Один 3-часовой интервал подробного прогноза. */
data class HourlyForecast(
    val timeMillis: Long,
    val temperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val description: String,
    val icon: String
)
