package com.example.weather.lab13

data class OwmResponse(
    val name: String,
    val main: Main,
    val wind: Wind,
    val weather: List<WeatherItem>
)

data class Main(
    val temp: Double,
    val humidity: Int,
    val pressure: Int
)

data class Wind(
    val speed: Double
)

data class WeatherItem(
    val main: String,
    val description: String,
    val icon: String
)

// ---- Forecast (5-day / 3-hour) -------------------------------------------

data class OwmForecastResponse(
    val list: List<ForecastItem>,
    val city: ForecastCity
)

data class ForecastCity(
    val name: String,
    val country: String
)

data class ForecastItem(
    val dt: Long,            // unix timestamp
    val main: ForecastMain,
    val weather: List<WeatherItem>,
    val wind: Wind,
    val dt_txt: String       // "2024-01-15 12:00:00"
)

data class ForecastMain(
    val temp: Double,
    val temp_min: Double,
    val temp_max: Double,
    val humidity: Int
)