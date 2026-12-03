package com.example.weather.app.data

enum class AppFontSize(val value: Int) {
    SMALL(0),
    NORMAL(1),
    LARGE(2);

    companion object {
        fun fromValue(value: Int): AppFontSize = entries.find { it.value == value } ?: NORMAL
    }
}
