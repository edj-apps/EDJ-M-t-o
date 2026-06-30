package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CustomAlert
import com.example.data.local.UserSettings
import com.example.data.local.WeatherReport
import com.example.data.model.City
import com.example.data.model.WeatherResponse
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val weather: WeatherResponse) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WeatherRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = WeatherRepository(database.weatherDao())
    }

    var weatherUiState: WeatherUiState by mutableStateOf(WeatherUiState.Loading)
        private set

    var currentCity: City by mutableStateOf(City.DEFAULT_CITIES.first())
        private set

    // Alerts currently active & popped on user screen as push simulation
    var activePushAlerts = mutableStateOf<List<String>>(emptyList())
        private set

    // Observables list
    val reports: StateFlow<List<WeatherReport>> = repository.allReports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val alerts: StateFlow<List<CustomAlert>> = repository.allAlerts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val settings: StateFlow<UserSettings> = repository.userSettings
        .map { it ?: UserSettings() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    init {
        // Load initial settings and fetch weather
        viewModelScope.launch {
            // Guarantee at least empty settings exists
            val direct = repository.getUserSettingsDirect()
            if (direct == null) {
                repository.saveUserSettings(UserSettings())
            } else {
                currentCity = City(
                    name = direct.defaultCityName,
                    latitude = direct.defaultLatitude,
                    longitude = direct.defaultLongitude,
                    region = "Favori"
                )
            }
            refreshWeather()
        }
    }

    fun selectCity(city: City) {
        currentCity = city
        viewModelScope.launch {
            val s = repository.getUserSettingsDirect() ?: UserSettings()
            repository.saveUserSettings(
                s.copy(
                    defaultCityName = city.name,
                    defaultLatitude = city.latitude,
                    defaultLongitude = city.longitude
                )
            )
            refreshWeather()
        }
    }

    var searchResults = mutableStateOf<List<City>>(emptyList())
        private set

    var isSearching = mutableStateOf(false)
        private set

    fun searchCities(query: String) {
        if (query.trim().length < 2) {
            searchResults.value = emptyList()
            return
        }
        isSearching.value = true
        viewModelScope.launch {
            try {
                val response = repository.searchCities(query)
                val cities = response.results?.map { result ->
                    City(
                        name = result.name,
                        latitude = result.latitude,
                        longitude = result.longitude,
                        region = listOfNotNull(result.admin1, result.country).joinToString(", ")
                    )
                } ?: emptyList()
                searchResults.value = cities
            } catch (e: Exception) {
                searchResults.value = emptyList()
            } finally {
                isSearching.value = false
            }
        }
    }

    fun clearSearch() {
        searchResults.value = emptyList()
    }

    fun selectCurrentLocation() {
        val context = getApplication<Application>()
        val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as? android.location.LocationManager ?: return
        
        val hasFineLocation = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasFineLocation || hasCoarseLocation) {
            try {
                val provider = if (locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
                    android.location.LocationManager.GPS_PROVIDER
                } else if (locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)) {
                    android.location.LocationManager.NETWORK_PROVIDER
                } else {
                    null
                }

                if (provider != null) {
                    val lastKnown = locationManager.getLastKnownLocation(provider)
                    if (lastKnown != null) {
                        val city = City(
                            name = "Ma Position",
                            latitude = lastKnown.latitude,
                            longitude = lastKnown.longitude,
                            region = "Géolocalisé"
                        )
                        selectCity(city)
                        return
                    }
                    
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                        locationManager.getCurrentLocation(
                            provider,
                            null,
                            context.mainExecutor
                        ) { location ->
                            if (location != null) {
                                val city = City(
                                    name = "Ma Position",
                                    latitude = location.latitude,
                                    longitude = location.longitude,
                                    region = "Géolocalisé"
                                )
                                selectCity(city)
                            }
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        locationManager.requestSingleUpdate(
                            provider,
                            object : android.location.LocationListener {
                                override fun onLocationChanged(location: android.location.Location) {
                                    val city = City(
                                        name = "Ma Position",
                                        latitude = location.latitude,
                                        longitude = location.longitude,
                                        region = "Géolocalisé"
                                    )
                                    selectCity(city)
                                }
                                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                                override fun onProviderEnabled(provider: String) {}
                                override fun onProviderDisabled(provider: String) {}
                            },
                            null
                        )
                    }
                }
            } catch (e: SecurityException) {
            }
        }
    }

    fun refreshWeather() {
        weatherUiState = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                val response = repository.fetchWeather(currentCity.latitude, currentCity.longitude)
                weatherUiState = WeatherUiState.Success(response)
                checkCustomAlertRules(response)
                
                // Cache metrics in SharedPreferences for fast widget loading
                val context = getApplication<Application>()
                val prefs = context.getSharedPreferences("WeatherWidgetPrefs", android.content.Context.MODE_PRIVATE)
                val currentTemp = response.current?.temperature_2m ?: 18.0
                val weatherCode = response.current?.weather_code ?: 0
                val description = com.example.ui.components.WeatherHelper.getWeatherDescription(weatherCode)
                val timeFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                val lastUpdate = "Mis à jour à " + timeFormat.format(java.util.Date())

                prefs.edit()
                    .putString("city_name", currentCity.name)
                    .putFloat("temp", currentTemp.toFloat())
                    .putString("description", description)
                    .putInt("weather_code", weatherCode)
                    .putString("last_update", lastUpdate)
                    .apply()

                // Dispatch updating signal to placed app widgets
                com.example.widget.EDJWeatherWidget.updateAllWidgets(context)

            } catch (e: Exception) {
                weatherUiState = WeatherUiState.Error(e.localizedMessage ?: "Erreur de connexion API")
            }
        }
    }

    // COMMUNITY ACTIONS
    fun submitReport(name: String, condition: String, temp: Double, details: String, imageUri: String? = null) {
        viewModelScope.launch {
            repository.insertReport(
                WeatherReport(
                    cityName = currentCity.name,
                    reporterName = name,
                    condition = condition,
                    temperature = temp,
                    details = details,
                    imageUri = imageUri
                )
            )
        }
    }

    fun deleteReport(report: WeatherReport) {
        viewModelScope.launch {
            repository.deleteReport(report)
        }
    }

    // ALERTS ACTIONS
    fun addAlert(alertType: String, threshold: Double) {
        viewModelScope.launch {
            repository.insertAlert(
                CustomAlert(
                    cityName = currentCity.name,
                    latitude = currentCity.latitude,
                    longitude = currentCity.longitude,
                    alertType = alertType,
                    threshold = threshold,
                    isEnabled = true
                )
            )
            // Recheck immediately on insertion
            if (weatherUiState is WeatherUiState.Success) {
                checkCustomAlertRules((weatherUiState as WeatherUiState.Success).weather)
            }
        }
    }

    fun toggleAlert(alert: CustomAlert) {
        viewModelScope.launch {
            repository.updateAlert(alert.copy(isEnabled = !alert.isEnabled))
        }
    }

    fun deleteAlert(alert: CustomAlert) {
        viewModelScope.launch {
            repository.deleteAlert(alert)
        }
    }

    // SETTINGS / THEMING CONFIGURATION ACTS
    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            val s = repository.getUserSettingsDirect() ?: UserSettings()
            repository.saveUserSettings(s.copy(themeMode = mode))
        }
    }

    fun updatePrimaryColor(hex: String) {
        viewModelScope.launch {
            val s = repository.getUserSettingsDirect() ?: UserSettings()
            repository.saveUserSettings(s.copy(primaryColorHex = hex))
        }
    }

    fun updateCustomBackground(uri: String?) {
        viewModelScope.launch {
            val s = repository.getUserSettingsDirect() ?: UserSettings()
            repository.saveUserSettings(s.copy(backgroundImageUri = uri))
        }
    }

    // Dismiss a triggered simulated notification banner
    fun dismissPushAlert(alertMsg: String) {
        activePushAlerts.value = activePushAlerts.value.filter { it != alertMsg }
    }

    // Check for extreme alerts based on customized thresholds
    private fun checkCustomAlertRules(weather: WeatherResponse) {
        val currentTemp = weather.current?.temperature_2m ?: return
        val currentRain = weather.current?.precipitation ?: 0.0
        val currentWind = weather.current?.wind_speed_10m ?: 0.0

        viewModelScope.launch {
            val alertRules = repository.getUserSettingsDirect() // To ensure sync
            // Gather all defined alert rules
            val userAlerts = repository.allAlerts.stateIn(viewModelScope).value
            val newTriggers = mutableListOf<String>()

            // 1. Built-in daily checks for extremes (e.g. Météo France "Vigilance orange/rouge" simulation)
            if (currentTemp > 35.0) {
                newTriggers.add("⚠️ VIGILANCE CANICULE À ${currentCity.name.uppercase()} : La température dépasse 35°C (Actuellement ${currentTemp}°C). Restez hydratés.")
            }
            if (currentTemp < -5.0) {
                newTriggers.add("⚠️ VIGILANCE GRAND FROID À ${currentCity.name.uppercase()} : Températures glaciales mesurées à ${currentTemp}°C. Limitez les sorties.")
            }
            if (currentWind > 80.0) {
                newTriggers.add("⚠️ ALERTE TEMPÊTE À ${currentCity.name.uppercase()} : Rafales mesurées à ${currentWind} km/h. Météo France recommande la plus grande prudence.")
            }

            // 2. User-specific thresholds configured in database
            alerts.value.forEach { rule ->
                if (rule.isEnabled && rule.cityName.lowercase() == currentCity.name.lowercase()) {
                    when (rule.alertType) {
                        "TOUGH_HEAT" -> {
                            if (currentTemp >= rule.threshold) {
                                newTriggers.add("🔥 ALERTE CHALEUR PERSONNALISÉE : La température à ${rule.cityName} est de ${currentTemp}°C (votre seuil : ${rule.threshold}°C).")
                            }
                        }
                        "DEEP_COLD" -> {
                            if (currentTemp <= rule.threshold) {
                                newTriggers.add("❄️ ALERTE GEL PERSONNALISÉE : Température mesurée à ${currentTemp}°C sous le seuil de ${rule.threshold}°C à ${rule.cityName}.")
                            }
                        }
                        "HEAVY_RAIN" -> {
                            if (currentRain >= rule.threshold) {
                                newTriggers.add("🌧️ ALERTE PRÉCIPITATIONS PERSONNALISÉE : Précipitations mesurées à ${currentRain} mm (votre seuil : ${rule.threshold} mm).")
                            }
                        }
                        "STRONG_WIND" -> {
                            if (currentWind >= rule.threshold) {
                                newTriggers.add("💨 ALERTE VENT PERSONNALISÉ : Vents violents soufflant à ${currentWind} km/h (votre seuil : ${rule.threshold} km/h).")
                            }
                        }
                    }
                }
            }

            if (newTriggers.isNotEmpty()) {
                activePushAlerts.value = newTriggers
            }
        }
    }
}
