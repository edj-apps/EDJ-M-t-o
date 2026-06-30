package com.example.data.repository

import com.example.data.api.WeatherApi
import com.example.data.local.WeatherDao
import com.example.data.local.WeatherReport
import com.example.data.local.CustomAlert
import com.example.data.local.UserSettings
import com.example.data.model.WeatherResponse
import kotlinx.coroutines.flow.Flow
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class WeatherRepository(private val weatherDao: WeatherDao) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val weatherApi = retrofit.create(WeatherApi::class.java)

    private val geocodingRetrofit = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val geocodingApi = geocodingRetrofit.create(com.example.data.api.GeocodingApi::class.java)

    // APP API CALLS
    suspend fun fetchWeather(lat: Double, lon: Double): WeatherResponse {
        return weatherApi.getForecast(latitude = lat, longitude = lon)
    }

    suspend fun searchCities(name: String): com.example.data.model.GeocodingResponse {
        return geocodingApi.searchCities(name = name)
    }

    // COMMUNITY REPORTS
    val allReports: Flow<List<WeatherReport>> = weatherDao.getAllReports()
    suspend fun insertReport(report: WeatherReport) = weatherDao.insertReport(report)
    suspend fun deleteReport(report: WeatherReport) = weatherDao.deleteReport(report)

    // CUSTOM ALERTS
    val allAlerts: Flow<List<CustomAlert>> = weatherDao.getAllAlerts()
    suspend fun insertAlert(alert: CustomAlert) = weatherDao.insertAlert(alert)
    suspend fun updateAlert(alert: CustomAlert) = weatherDao.updateAlert(alert)
    suspend fun deleteAlert(alert: CustomAlert) = weatherDao.deleteAlert(alert)

    // USER SETTINGS
    val userSettings: Flow<UserSettings?> = weatherDao.getUserSettingsFlow()
    suspend fun getUserSettingsDirect(): UserSettings? = weatherDao.getUserSettings()
    suspend fun saveUserSettings(settings: UserSettings) = weatherDao.saveUserSettings(settings)
}
