package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.WeatherUiState
import com.example.ui.WeatherViewModel
import com.example.ui.components.WeatherHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetPlaygroundScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    var selectedStyle by remember { mutableStateOf("glass") } // simple, glass, detailed
    val weatherState = viewModel.weatherUiState

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Widgets Interactifs", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Explanatory guidelines
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "EDJ Météo Widgets de l'Écran d'Accueil",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "En plus du composant système natif 'EDJWeatherWidget' installé dans Android, vous pouvez tester ci-dessous l'affichage et l'interactivité de vos widgets directement depuis l'application.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Selector
            item {
                Text(
                    "Choisissez le style de votre widget interactif :",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StyleChip(text = "Épuré Simple", isSelected = selectedStyle == "simple", onClick = { selectedStyle = "simple" }, modifier = Modifier.weight(1f))
                    StyleChip(text = "Reflet Givré", isSelected = selectedStyle == "glass", onClick = { selectedStyle = "glass" }, modifier = Modifier.weight(1f))
                    StyleChip(text = "Riche Détails", isSelected = selectedStyle == "detailed", onClick = { selectedStyle = "detailed" }, modifier = Modifier.weight(1f))
                }
            }

            // Real Interactive Widget Canvas
            item {
                Text(
                    "Aperçu et Interaction (Simulation)",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (weatherState) {
                        is WeatherUiState.Loading -> {
                            CircularProgressIndicator(color = Color.White)
                        }
                        is WeatherUiState.Error -> {
                            Text("Sélectionnez une ville valide pour charger le widget.", color = Color.White)
                        }
                        is WeatherUiState.Success -> {
                            val info = weatherState.weather
                            val currentCode = info.current?.weather_code ?: 0
                            val currentTemp = info.current?.temperature_2m ?: 18.0
                            val humidity = info.current?.relative_humidity_2m
                            val windSpeed = info.current?.wind_speed_10m

                            WidgetStyleRenderer(
                                style = selectedStyle,
                                cityName = viewModel.currentCity.name,
                                temp = currentTemp,
                                code = currentCode,
                                humidity = humidity,
                                windSpeed = windSpeed,
                                onRefreshClick = { viewModel.refreshWeather() }
                            )
                        }
                    }
                }
            }

            // Help info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.TouchApp, contentDescription = "Tuto", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Interactivité Intégrée", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Vous pouvez cliquer sur le bouton de rafraîchissement au sein des aperçus pour actualiser instantanément les requêtes réseau chez Météo France. Ces widgets sont programmés rétrocompatibles de l'écran d'accueil.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StyleChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = modifier,
        contentPadding = PaddingValues(4.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun WidgetStyleRenderer(
    style: String,
    cityName: String,
    temp: Double,
    code: Int,
    humidity: Double? = null,
    windSpeed: Double? = null,
    onRefreshClick: () -> Unit
) {
    val icon = WeatherHelper.getWeatherIcon(code)
    val description = WeatherHelper.getWeatherDescription(code)

    when (style) {
        "simple" -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("EDJ Météo", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(cityName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        Text(description, fontSize = 12.sp, color = Color.Gray)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${temp.toInt()}°", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E293B))
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(icon, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(36.dp))
                    }
                }
            }
        }
        "glass" -> {
            // Elegant glassmorphism visual simulation
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.25f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(cityName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Actu en temps réel • EDJ", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        IconButton(
                            onClick = onRefreshClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Cached, contentDescription = "Rafraichir", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(description, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                        }
                        Text("${temp.toInt()}°C", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
        }
        "detailed" -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0F172A),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("EDJ MÉTÉO DETAIL", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                            Text(cityName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(description, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        Row {
                            val windText = if (windSpeed != null) "${windSpeed.toInt()} km/h" else "18 km/h"
                            Icon(Icons.Filled.Air, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(windText, fontSize = 10.sp, color = Color.LightGray)
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            val humidityText = if (humidity != null) "${humidity.toInt()}%" else "64%"
                            Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(humidityText, fontSize = 10.sp, color = Color.LightGray)
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Icon(icon, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(40.dp))
                        Text("${temp.toInt()}°", fontSize = 42.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
            }
        }
    }
}
