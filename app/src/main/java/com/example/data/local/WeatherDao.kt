package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    // Communauté Reports
    @Query("SELECT * FROM weather_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<WeatherReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: WeatherReport)

    @Delete
    suspend fun deleteReport(report: WeatherReport)

    // Alertes personnalisées
    @Query("SELECT * FROM custom_alerts")
    fun getAllAlerts(): Flow<List<CustomAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: CustomAlert)

    @Update
    suspend fun updateAlert(alert: CustomAlert)

    @Delete
    suspend fun deleteAlert(alert: CustomAlert)

    // Paramètres utilisateur
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun getUserSettingsFlow(): Flow<UserSettings?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getUserSettings(): UserSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserSettings(settings: UserSettings)
}
