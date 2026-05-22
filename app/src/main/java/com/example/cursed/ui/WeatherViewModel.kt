package com.example.cursed.ui

import android.content.Context
import com.example.cursed.R
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cursed.data.local.CityStorage
import com.example.cursed.data.model.CityWeather
import com.example.cursed.data.repository.WeatherRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import javax.net.ssl.SSLHandshakeException

data class WeatherScreenState(
    val isLoading: Boolean = false,
    val items: List<CityWeather> = emptyList(),
    val errorMessage: String? = null
)

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val appContext: Context,
    private val cityStorage: CityStorage
) : ViewModel() {
    private val _screenState = MutableLiveData(WeatherScreenState(isLoading = true))
    val screenState: LiveData<WeatherScreenState> = _screenState

    private val initialCities = listOf("Samara", "Moscow", "Saint Petersburg")

    init {
        loadInitialCities()
    }

    fun loadInitialCities() {
        _screenState.value = _screenState.value?.copy(isLoading = true, errorMessage = null)
        val citiesToLoad = cityStorage.getSavedCities() ?: initialCities

        viewModelScope.launch {
            val results = citiesToLoad.map { cityName ->
                async {
                    runCatching { repository.loadWeatherForCity(cityName) }
                }
            }.awaitAll()
            val loadedItems = results.mapNotNull { it.getOrNull() }
            val firstError = results.firstOrNull { it.isFailure }?.exceptionOrNull()

            _screenState.value = when {
                loadedItems.isNotEmpty() -> WeatherScreenState(items = loadedItems)
                citiesToLoad.isEmpty() -> WeatherScreenState(items = emptyList())
                else -> WeatherScreenState(
                    items = emptyList(),
                    errorMessage = firstError?.userMessage(appContext)
                        ?: appContext.getString(R.string.error_failed_starter_load)
                )
            }
        }
    }

    fun addCity(cityName: String) {
        val normalizedCity = cityName.trim()
        if (normalizedCity.isBlank()) {
            _screenState.value = _screenState.value?.copy(
                errorMessage = appContext.getString(R.string.error_enter_city_name)
            )
            return
        }

        val currentState = _screenState.value ?: WeatherScreenState()
        if (currentState.items.any { it.cityName.equals(normalizedCity, ignoreCase = true) }) {
            _screenState.value = currentState.copy(
                errorMessage = appContext.getString(R.string.error_city_exists)
            )
            return
        }

        _screenState.value = currentState.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            runCatching { repository.loadWeatherForCity(normalizedCity) }
                .onSuccess { cityWeather ->
                    val updatedItems = (_screenState.value?.items ?: currentState.items) + cityWeather
                    cityStorage.saveCities(updatedItems.map { it.cityName })
                    _screenState.value = WeatherScreenState(items = updatedItems)
                }
                .onFailure { error ->
                    _screenState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = error.userMessage(appContext)
                            ?: appContext.getString(R.string.error_failed_forecast)
                    )
                }
        }
    }

    fun removeCity(cityName: String) {
        val currentState = _screenState.value ?: return
        val updatedItems = currentState.items.filterNot { it.cityName == cityName }
        cityStorage.saveCities(updatedItems.map { it.cityName })
        _screenState.value = currentState.copy(
            items = updatedItems,
            errorMessage = null
        )
    }
}

class WeatherViewModelFactory(
    private val repository: WeatherRepository,
    private val appContext: Context,
    private val cityStorage: CityStorage
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(repository, appContext, cityStorage) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

private fun Throwable.userMessage(context: Context): String? = when {
    this is SSLHandshakeException -> context.getString(R.string.error_ssl_validation)
    message?.contains("chain validation failed", ignoreCase = true) == true -> {
        context.getString(R.string.error_ssl_validation)
    }
    cause is SSLHandshakeException -> context.getString(R.string.error_ssl_validation)
    cause?.message?.contains("chain validation failed", ignoreCase = true) == true -> {
        context.getString(R.string.error_ssl_validation)
    }
    else -> message
}
