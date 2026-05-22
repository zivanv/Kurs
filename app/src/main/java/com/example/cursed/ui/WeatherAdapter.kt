package com.example.cursed.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.cursed.data.model.CityWeather
import com.example.cursed.data.model.WeatherDay
import com.example.cursed.databinding.ItemCityWeatherBinding

class WeatherAdapter(
    private val onRemoveClick: (String) -> Unit
) : RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder>() {
    private val items = mutableListOf<CityWeather>()

    fun submitList(newItems: List<CityWeather>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeatherViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemCityWeatherBinding.inflate(inflater, parent, false)
        return WeatherViewHolder(binding, onRemoveClick)
    }

    override fun onBindViewHolder(holder: WeatherViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class WeatherViewHolder(
        private val binding: ItemCityWeatherBinding,
        private val onRemoveClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CityWeather) = with(binding) {
            cityNameText.text = item.cityName
            cityMetaText.text = binding.root.context.getString(
                com.example.cursed.R.string.city_meta_template,
                item.country,
                item.timezone
            )
            currentWeatherText.text = binding.root.context.getString(
                com.example.cursed.R.string.current_weather_template,
                item.currentTemperature,
                item.currentDescription,
                item.currentWindSpeed
            )
            removeCityButton.setOnClickListener { onRemoveClick(item.cityName) }
            emptyForecastText.isVisible = item.dailyForecast.isEmpty()
            forecastContainer.removeAllViews()
            item.dailyForecast.forEach { day ->
                forecastContainer.addView(createDayView(forecastContainer, day))
            }
        }

        private fun createDayView(parent: LinearLayout, day: WeatherDay): View {
            val inflater = LayoutInflater.from(parent.context)
            val row = inflater.inflate(com.example.cursed.R.layout.item_day_forecast, parent, false)
            val binding = com.example.cursed.databinding.ItemDayForecastBinding.bind(row)
            binding.dateText.text = day.date
            binding.descriptionChip.text = day.description
            binding.temperatureText.text = parent.context.getString(
                com.example.cursed.R.string.day_temperature_template,
                day.minTemperature,
                day.maxTemperature
            )
            binding.extraText.text = parent.context.getString(
                com.example.cursed.R.string.day_extra_template,
                day.precipitationProbability,
                day.maxWindSpeed
            )
            return row
        }
    }
}
