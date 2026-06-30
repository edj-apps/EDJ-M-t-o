package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

fun parseHexColor(hexString: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hexString))
    } catch (e: Exception) {
        Color(0xFF0288D1) // default lovely light blue Météo
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    customPrimaryHex: String = "#0288D1",
    content: @Composable () -> Unit,
) {
    val primaryColor = parseHexColor(customPrimaryHex)
    
    val CustomLightColorScheme = lightColorScheme(
        primary = primaryColor,
        onPrimary = Color.White,
        primaryContainer = primaryColor.copy(alpha = 0.15f),
        onPrimaryContainer = primaryColor,
        secondary = primaryColor.copy(alpha = 0.8f),
        onSecondary = Color.White,
        background = Color(0xFFF3F6FA),
        surface = Color.White,
        onBackground = Color(0xFF1C131F),
        onSurface = Color(0xFF1C1B1F),
    )

    val CustomDarkColorScheme = darkColorScheme(
        primary = primaryColor,
        onPrimary = Color.Black,
        primaryContainer = primaryColor.copy(alpha = 0.25f),
        onPrimaryContainer = primaryColor,
        secondary = primaryColor.copy(alpha = 0.8f),
        onSecondary = Color.Black,
        background = Color(0xFF111418),
        surface = Color(0xFF1F242D),
        onBackground = Color(0xFFE2E2E6),
        onSurface = Color(0xFFE2E2E6),
    )

    MaterialTheme(
        colorScheme = if (darkTheme) CustomDarkColorScheme else CustomLightColorScheme,
        typography = Typography,
        content = content
    )
}
