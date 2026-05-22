package com.example.cursed.data.repository

import android.content.Context
import com.example.cursed.R
import com.example.cursed.data.model.CityWeather
import com.example.cursed.data.model.WeatherDay
import com.example.cursed.data.network.ApiNinjasService
import com.example.cursed.data.network.OpenMeteoService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class WeatherRepository(
    private val appContext: Context,
    private val apiNinjasService: ApiNinjasService,
    private val openMeteoService: OpenMeteoService,
    private val apiKey: String
) {
    suspend fun loadWeatherForCity(cityName: String): CityWeather {
        if (apiKey.isBlank()) {
            throw IllegalStateException(appContext.getString(R.string.error_missing_api_key))
        }

        val city = apiNinjasService.getCityCoordinates(apiKey = apiKey, cityName = cityName.trim())
            .firstOrNull()
            ?: throw IllegalArgumentException(appContext.getString(R.string.error_city_not_found, cityName))

        val forecast = openMeteoService.getForecast(latitude = city.latitude, longitude = city.longitude)

        // Получаем локаль устройства для правильного форматирования даты
        val locale = appContext.resources.configuration.locales[0]
        val dateFormat = SimpleDateFormat("dd MMM", locale)

        val days = forecast.daily.time.indices.map { index ->
            WeatherDay(
                date = formatDate(forecast.daily.time[index], dateFormat),
                description = weatherDescription(forecast.daily.weather_code[index]),
                minTemperature = forecast.daily.temperature_2m_min[index].roundToInt(),
                maxTemperature = forecast.daily.temperature_2m_max[index].roundToInt(),
                precipitationProbability = forecast.daily.precipitation_probability_max[index],
                maxWindSpeed = forecast.daily.wind_speed_10m_max[index].roundToInt()
            )
        }

        return CityWeather(
            cityName = city.name,
            country = city.country,
            timezone = forecast.timezone,
            currentTemperature = forecast.current.temperature_2m.roundToInt(),
            currentWindSpeed = forecast.current.wind_speed_10m.roundToInt(),
            currentDescription = weatherDescription(forecast.current.weather_code),
            dailyForecast = days
        )
    }

    private fun formatDate(dateString: String, dateFormat: SimpleDateFormat): String {
        return try {
            // Парсим строку даты в формате ISO (yyyy-MM-dd)
            val parts = dateString.split("-")
            if (parts.size == 3) {
                val year = parts[0].toInt()
                val month = parts[1].toInt() - 1 // Month в Date начинается с 0
                val day = parts[2].toInt()

                val calendar = java.util.Calendar.getInstance()
                calendar.set(year, month, day)
                dateFormat.format(calendar.time)
            } else {
                dateString
            }
        } catch (e: Exception) {
            dateString // Возвращаем исходную строку в случае ошибки
        }
    }

    private fun weatherDescription(code: Int): String = appContext.getString(
        when (code) {
            // Ясное небо
            0 -> R.string.weather_clear

            // Переменная облачность
            1, 2, 3 -> R.string.weather_partly_cloudy

            // Туман
            45, 48 -> R.string.weather_fog

            // Морось
            51, 53, 55 -> R.string.weather_drizzle

            // Ледяная морось
            56, 57 -> R.string.weather_freezing_drizzle

            // Дождь
            61, 63, 65 -> R.string.weather_rain

            // Ледяной дождь
            66, 67 -> R.string.weather_freezing_rain

            // Снег
            71, 73, 75, 77 -> R.string.weather_snow

            // Ливневые дожди
            80, 81, 82 -> R.string.weather_rain_showers

            // Снежные ливни
            85, 86 -> R.string.weather_snow_showers

            // Гроза
            95 -> R.string.weather_thunderstorm

            // Гроза с градом
            96, 99 -> R.string.weather_thunderstorm_hail

            // По умолчанию
            else -> R.string.weather_no_details
        }
    )
}