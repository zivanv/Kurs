package com.example.cursed.data.model

data class WeatherForecastResponse(
    val timezone: String,
    val current: CurrentWeatherDto,
    val daily: DailyWeatherDto
)

data class CurrentWeatherDto(
    val temperature_2m: Double,
    val wind_speed_10m: Double,
    val weather_code: Int
)

data class DailyWeatherDto(
    val time: List<String>,
    val weather_code: List<Int>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val precipitation_probability_max: List<Int>,
    val wind_speed_10m_max: List<Double>
)
