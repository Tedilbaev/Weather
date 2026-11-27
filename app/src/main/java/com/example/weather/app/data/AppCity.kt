package com.example.weather.app.data

data class AppCity(val id: Long = 0, val name: String, val note: String = "")

data class CityWeather(
    val cityId: Long,
    val cityName: String,
    val temperature: Double,
    val description: String,
    val humidity: Int,
    val windSpeed: Double
)
