package com.example.cursed.data.model

data class WeatherDay(
    val date: String,
    val description: String,
    val minTemperature: Int,
    val maxTemperature: Int,
    val precipitationProbability: Int,
    val maxWindSpeed: Int
)

data class CityWeather(
    val cityName: String,
    val country: String,
    val timezone: String,
    val currentTemperature: Int,
    val currentWindSpeed: Int,
    val currentDescription: String,
    val dailyForecast: List<WeatherDay>
)
