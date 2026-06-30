package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.City
import com.example.data.model.WeatherResponse
import com.example.ui.WeatherUiState
import com.example.ui.WeatherViewModel
import com.example.ui.components.WeatherHelper
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherHomeScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val weatherState = viewModel.weatherUiState
    var showCitySearch by remember { mutableStateOf(false) }

    val currentCode = when (weatherState) {
        is WeatherUiState.Success -> weatherState.weather.current?.weather_code ?: 0
        else -> 0
    }
    val isDay = when (weatherState) {
        is WeatherUiState.Success -> (weatherState.weather.current?.is_day ?: 1) == 1
        else -> true
    }

    // Dynamic background customizer
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Draw image or atmospheric gradient
        if (!settings.backgroundImageUri.isNullOrEmpty()) {
            AsyncImage(
                model = settings.backgroundImageUri,
                contentDescription = "Fond d'écran météo personnalisé",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Soft overlay to maintain text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
            )
        } else {
            val gradientColors = WeatherHelper.getWeatherGradient(currentCode, isDay)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = gradientColors
                        )
                    )
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White
                    ),
                    title = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { showCitySearch = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = "Localisation",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = viewModel.currentCity.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Filled.ArrowDropDown,
                                    contentDescription = "Changer de ville",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "Météo France & APIs Fiables",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.refreshWeather() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Actualiser", tint = Color.White)
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (weatherState) {
                    is WeatherUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = Color.White)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Récupération en temps réel...", color = Color.White)
                            }
                        }
                    }
                    is WeatherUiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.Black.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Filled.Error,
                                        contentDescription = "Erreur",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Erreur: ${weatherState.message}",
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(onClick = { viewModel.refreshWeather() }) {
                                        Text("Réessayer")
                                    }
                                }
                            }
                        }
                    }
                    is WeatherUiState.Success -> {
                        WeatherContent(
                            weather = weatherState.weather,
                            city = viewModel.currentCity,
                            onSearchRequest = { showCitySearch = true }
                        )
                    }
                }

                // City Select Dialog
                if (showCitySearch) {
                    var query by remember { mutableStateOf("") }
                    val searchResults = viewModel.searchResults.value
                    val isSearching = viewModel.isSearching.value
                    val context = LocalContext.current

                    val permissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestMultiplePermissions()
                    ) { permissions ->
                        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
                        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
                        if (fineGranted || coarseGranted) {
                            viewModel.selectCurrentLocation()
                            showCitySearch = false
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                "Autorisation de localisation refusée.",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    // Trigger searching logic periodically with 500ms debounce
                    LaunchedEffect(query) {
                        if (query.trim().length >= 2) {
                            kotlinx.coroutines.delay(500)
                            viewModel.searchCities(query)
                        } else {
                            viewModel.clearSearch()
                        }
                    }

                    AlertDialog(
                        onDismissRequest = { 
                            showCitySearch = false 
                            viewModel.clearSearch()
                        },
                        title = { Text("Sélectionnez une ville") },
                        text = {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    label = { Text("Rechercher une ville...") },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (query.isNotEmpty()) {
                                            IconButton(onClick = { query = "" }) {
                                                Icon(Icons.Filled.Close, contentDescription = "Effacer")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                )

                                // Geolocation Button
                                Button(
                                    onClick = {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(Icons.Filled.MyLocation, contentDescription = "GPS")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Utiliser ma position")
                                }

                                if (isSearching) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                } else {
                                    val listToShow = if (query.trim().length < 2) City.DEFAULT_CITIES else searchResults
                                    
                                    if (query.trim().length >= 2 && listToShow.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "Aucune ville trouvée",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = if (query.trim().length < 2) "Villes principales :" else "Résultats de recherche :",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        LazyColumn(
                                            modifier = Modifier.heightIn(max = 280.dp)
                                        ) {
                                            items(listToShow) { city ->
                                                ListItem(
                                                    headlineContent = { Text(city.name, fontWeight = FontWeight.SemiBold) },
                                                    supportingContent = { Text(city.region) },
                                                    leadingContent = {
                                                        Icon(
                                                            Icons.Filled.LocationCity,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary
                                                        )
                                                    },
                                                    modifier = Modifier.clickable {
                                                        viewModel.selectCity(city)
                                                        viewModel.clearSearch()
                                                        showCitySearch = false
                                                    }
                                                )
                                                HorizontalDivider()
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { 
                                showCitySearch = false 
                                viewModel.clearSearch()
                            }) {
                                Text("Fermer")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherContent(
    weather: WeatherResponse,
    city: City,
    onSearchRequest: () -> Unit
) {
    val current = weather.current ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Temperature & Condition Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                
                // Icon
                val icon = WeatherHelper.getWeatherIcon(current.weather_code)
                Icon(
                    imageVector = icon,
                    contentDescription = "Météo actuelle",
                    tint = Color.White,
                    modifier = Modifier.size(100.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Degree
                Text(
                    text = "${current.temperature_2m.toInt()}°C",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                // Condition string
                Text(
                    text = WeatherHelper.getWeatherDescription(current.weather_code),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )

                // Apparent temperature
                current.apparent_temperature?.let {
                    Text(
                        text = "Ressenti ${it.toInt()}°C",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Details cards (wind, humidity, rain)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Water, contentDescription = "Humidité", tint = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Humidité", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("${current.relative_humidity_2m ?: 0}%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    VerticalDivider(color = Color.White.copy(alpha = 0.3f), modifier = Modifier.height(40.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Air, contentDescription = "Vent", tint = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Vent", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("${current.wind_speed_10m ?: 0.0} km/h", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    VerticalDivider(color = Color.White.copy(alpha = 0.3f), modifier = Modifier.height(40.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Opacity, contentDescription = "Précipitations", tint = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Pluie", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("${current.precipitation ?: 0.0} mm", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Hourly Forecast (Horizontal row)
        item {
            Text(
                "Prévisions horaires",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            val hourly = weather.hourly
            if (hourly != null && hourly.time.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Show next 24 elements
                    val limit = minOf(hourly.time.size, 24)
                    items((0 until limit).toList()) { index ->
                        val timeStr = hourly.time[index]
                        val tempVal = hourly.temperature_2m[index]
                        val codeVal = hourly.weather_code?.get(index) ?: 0
                        val hour = try {
                            val formatIn = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
                            val formatOut = SimpleDateFormat("HH:mm", Locale.getDefault())
                            formatOut.format(formatIn.parse(timeStr)!!)
                        } catch (e: Exception) {
                            timeStr.takeLast(5)
                        }

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.12f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(hour, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                Spacer(modifier = Modifier.height(6.dp))
                                Icon(
                                    imageVector = WeatherHelper.getWeatherIcon(codeVal),
                                    contentDescription = "Code $codeVal",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("${tempVal.toInt()}°", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 7-Day Forecast Card
        item {
            Text(
                "Prévisions sur 7 jours",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            val daily = weather.daily
            if (daily != null && daily.time.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        (0 until daily.time.size).forEach { index ->
                            val dateStr = daily.time[index]
                            val weatherCode = daily.weather_code[index]
                            val maxTemp = daily.temperature_2m_max[index]
                            val minTemp = daily.temperature_2m_min[index]

                            val dayName = try {
                                val formatIn = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                val formatOut = SimpleDateFormat("EEEE d MMM", Locale.FRANCE)
                                val parsed = formatIn.parse(dateStr)
                                formatOut.format(parsed!!).replaceFirstChar { it.uppercase() }
                            } catch (e: Exception) {
                                dateStr
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = dayName,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.weight(2.2f)
                                )

                                Icon(
                                    imageVector = WeatherHelper.getWeatherIcon(weatherCode),
                                    contentDescription = "Description",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .weight(0.8f)
                                )

                                Text(
                                    text = "${maxTemp.toInt()}° / ${minTemp.toInt()}°",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1.2f)
                                )
                            }

                            if (index < daily.time.size - 1) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                            }
                        }
                    }
                }
            }
        }
    }
}
