package com.example.cursed.data.local

import android.content.Context
import org.json.JSONArray

class CityStorage(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSavedCities(): List<String>? {
        if (!preferences.contains(KEY_SAVED_CITIES)) return null

        val rawJson = preferences.getString(KEY_SAVED_CITIES, null).orEmpty()
        if (rawJson.isBlank()) return emptyList()

        val jsonArray = JSONArray(rawJson)
        return buildList {
            for (index in 0 until jsonArray.length()) {
                add(jsonArray.getString(index))
            }
        }
    }

    fun saveCities(cities: List<String>) {
        val jsonArray = JSONArray()
        cities.forEach(jsonArray::put)
        preferences.edit()
            .putString(KEY_SAVED_CITIES, jsonArray.toString())
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "weather_prefs"
        const val KEY_SAVED_CITIES = "saved_cities"
    }
}
