package com.example.cursed

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.cursed.data.local.CityStorage
import com.example.cursed.data.network.NetworkModule
import com.example.cursed.data.repository.WeatherRepository
import com.example.cursed.databinding.ActivityMainBinding
import com.example.cursed.ui.WeatherAdapter
import com.example.cursed.ui.WeatherViewModel
import com.example.cursed.ui.WeatherViewModelFactory

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val viewModel: WeatherViewModel by viewModels {
        WeatherViewModelFactory(
            WeatherRepository(
                appContext = applicationContext,
                apiNinjasService = NetworkModule.apiNinjasService,
                openMeteoService = NetworkModule.openMeteoService,
                apiKey = BuildConfig.API_NINJAS_KEY
            ),
            appContext = applicationContext,
            cityStorage = CityStorage(applicationContext)
        )
    }

    private val weatherAdapter by lazy {
        WeatherAdapter(onRemoveClick = viewModel::removeCity)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsets()
        setupList()
        setupActions()
        observeState()
    }

    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun setupList() {
        binding.weatherRecyclerView.adapter = weatherAdapter
    }

    private fun setupActions() = with(binding) {
        addCityButton.setOnClickListener { submitCity() }
        cityInputEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitCity()
                true
            } else {
                false
            }
        }
        retryButton.setOnClickListener { viewModel.loadInitialCities() }
    }

    private fun observeState() {
        viewModel.screenState.observe(this) { state ->
            binding.progressBar.isVisible = state.isLoading
            binding.emptyStateGroup.isVisible = state.items.isEmpty() && !state.isLoading
            binding.retryButton.isVisible = state.items.isEmpty() && state.errorMessage != null
            binding.errorText.isVisible = state.errorMessage != null
            binding.errorText.text = state.errorMessage
            weatherAdapter.submitList(state.items)
        }
    }

    private fun submitCity() {
        val city = binding.cityInputEditText.text?.toString().orEmpty()
        viewModel.addCity(city)
        binding.cityInputEditText.text?.clear()
    }
}
