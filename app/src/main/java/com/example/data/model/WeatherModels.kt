package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentWeather?,
    val hourly: HourlyForecast?,
    val daily: DailyForecast?
)

@JsonClass(generateAdapter = true)
data class CurrentWeather(
    val time: String,
    val temperature_2m: Double,
    val relative_humidity_2m: Double?,
    val apparent_temperature: Double?,
    val is_day: Int?,
    val precipitation: Double?,
    val rain: Double?,
    val showers: Double?,
    val snowfall: Double?,
    val weather_code: Int,
    val wind_speed_10m: Double?
)

@JsonClass(generateAdapter = true)
data class HourlyForecast(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val weather_code: List<Int>?
)

@JsonClass(generateAdapter = true)
data class DailyForecast(
    val time: List<String>,
    val weather_code: List<Int>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>
)

data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val region: String
) {
    companion object {
        val DEFAULT_CITIES = listOf(
            City("Paris", 48.8566, 2.3522, "Île-de-France"),
            City("Marseille", 43.2965, 5.3698, "Provence-Alpes-Côte d'Azur"),
            City("Lyon", 45.7640, 4.8357, "Auvergne-Rhône-Alpes"),
            City("Toulouse", 43.6047, 1.4442, "Occitanie"),
            City("Nice", 43.7102, 7.2620, "Provence-Alpes-Côte d'Azur"),
            City("Nantes", 47.2184, -1.5536, "Pays de la Loire"),
            City("Strasbourg", 48.5734, 7.7521, "Grand Est"),
            City("Montpellier", 43.6108, 3.8767, "Occitanie"),
            City("Bordeaux", 44.8378, -0.5792, "Nouvelle-Aquitaine"),
            City("Lille", 50.6292, 3.0573, "Hauts-de-France"),
            City("Rennes", 48.1173, -1.6778, "Bretagne"),
            City("Reims", 49.2583, 4.0317, "Grand Est")
        )
    }
}
