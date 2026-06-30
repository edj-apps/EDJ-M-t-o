package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object WeatherHelper {

    fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "Ciel dégagé"
            1 -> "Principalement dégagé"
            2 -> "Partiellement nuageux"
            3 -> "Couvert / Nuageux"
            45, 48 -> "Brouillard"
            51, 53, 55 -> "Bruine légère"
            56, 57 -> "Bruine verglaçante"
            61 -> "Pluie faible"
            63 -> "Pluie modérée"
            65 -> "Pluie forte"
            66, 67 -> "Pluie verglaçante"
            71 -> "Chutes de neige faibles"
            73 -> "Chutes de neige modérées"
            75 -> "Grosses chutes de neige"
            77 -> "Grains de neige"
            80, 81, 82 -> "Averses de pluie"
            85, 86 -> "Averses de neige"
            95 -> "Orage modéré"
            96, 99 -> "Orage avec grêle"
            else -> "Conditions variables"
        }
    }

    fun getWeatherIcon(code: Int): ImageVector {
        return when (code) {
            0, 1 -> Icons.Filled.WbSunny
            2, 3 -> Icons.Filled.Cloud
            45, 48 -> Icons.Filled.BlurOn
            51, 53, 54, 55, 61, 63, 65 -> Icons.Filled.WaterDrop
            71, 73, 75, 77 -> Icons.Filled.AcUnit
            80, 81, 82, 85, 86 -> Icons.Filled.WaterDrop // dynamic precipitation icon
            95, 96, 99 -> Icons.Filled.FlashOn
            else -> Icons.Filled.WbCloudy
        }
    }

    fun getWeatherGradient(code: Int, isDay: Boolean): List<Color> {
        return if (isDay) {
            when (code) {
                // Clear / Sunny
                0, 1 -> listOf(Color(0xFF29B6F6), Color(0xFF0288D1))
                // Cloudy
                2, 3 -> listOf(Color(0xFF90A4AE), Color(0xFF455A64))
                // Fog
                45, 48 -> listOf(Color(0xFFB0BEC5), Color(0xFF78909C))
                // Rain / Drizzle
                51, 53, 55, 61, 63, 65, 80, 81, 82 -> listOf(Color(0xFF64B5F6), Color(0xFF1565C0))
                // Snow
                71, 73, 75, 77, 85, 86 -> listOf(Color(0xFFE0F7FA), Color(0xFF4DD0E1))
                // Storm
                95, 96, 99 -> listOf(Color(0xFF5E35B1), Color(0xFF1E0A4E))
                else -> listOf(Color(0xFF0288D1), Color(0xFF01579B))
            }
        } else {
            // Night versions (deeper shades)
            when (code) {
                0, 1 -> listOf(Color(0xFF0D47A1), Color(0xFF020A1C))
                2, 3 -> listOf(Color(0xFF263238), Color(0xFF10171a))
                45, 48 -> listOf(Color(0xFF37474F), Color(0xFF1C2833))
                51, 53, 55, 61, 63, 65, 80, 81, 82 -> listOf(Color(0xFF1A237E), Color(0xFF050B24))
                71, 73, 75, 77, 85, 86 -> listOf(Color(0xFF122C44), Color(0xFF071424))
                95, 96, 99 -> listOf(Color(0xFF311B92), Color(0xFF0A0025))
                else -> listOf(Color(0xFF1A237E), Color(0xFF0C1033))
            }
        }
    }
}
