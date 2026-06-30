package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_reports")
data class WeatherReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cityName: String,
    val reporterName: String,
    val condition: String, // Ensoleillé, Pluvieux, Nuageux, Enneigé, Orageux
    val temperature: Double,
    val details: String,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_alerts")
data class CustomAlert(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val alertType: String, // TOUGHT_HEAT (Chaleur), DEEP_COLD (Grand Froid), HEAVY_RAIN (Pluie forte), STRONG_WIND (Vent violent)
    val threshold: Double, // Valeur limite (°C, mm, km/h)
    val isEnabled: Boolean = true,
    val triggeredMessage: String? = null,
    val lastTriggeredTime: Long = 0
)

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    val primaryColorHex: String = "#0288D1", // Couleur par défaut: beau bleu
    val backgroundImageUri: String? = null, // personnalisé si non-nul, sinon dynamique
    val defaultCityName: String = "Paris",
    val defaultLatitude: Double = 48.8566,
    val defaultLongitude: Double = 2.3522
)
