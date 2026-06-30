package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.WeatherViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()
            
            // Dynamic theme selection based on preferences stored in Room DB
            MyApplicationTheme(
                darkTheme = when (settings.themeMode) {
                    "LIGHT" -> false
                    "DARK" -> true
                    else -> androidx.compose.foundation.isSystemInDarkTheme()
                },
                customPrimaryHex = settings.primaryColorHex
            ) {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContainer(viewModel: WeatherViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "weather_home"

    val activePushAlerts by viewModel.activePushAlerts

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "weather_home",
                        onClick = { navController.navigate("weather_home") { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.Cloud, contentDescription = "Détails") },
                        label = { Text("Météo", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "alerts",
                        onClick = { navController.navigate("alerts") { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.Warning, contentDescription = "Alerte") },
                        label = { Text("Alertes", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "widget_playground",
                        onClick = { navController.navigate("widget_playground") { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.Widgets, contentDescription = "Widgets") },
                        label = { Text("Widgets", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "community",
                        onClick = { navController.navigate("community") { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.People, contentDescription = "Communauté") },
                        label = { Text("Communauté", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "theme_settings",
                        onClick = { navController.navigate("theme_settings") { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.Palette, contentDescription = "Style") },
                        label = { Text("Style", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "weather_home",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                composable("weather_home") {
                    WeatherHomeScreen(viewModel = viewModel)
                }
                composable("alerts") {
                    AlertsScreen(viewModel = viewModel)
                }
                composable("widget_playground") {
                    WidgetPlaygroundScreen(viewModel = viewModel)
                }
                composable("community") {
                    CommunityScreen(viewModel = viewModel)
                }
                composable("theme_settings") {
                    ThemeSettingsScreen(viewModel = viewModel)
                }
            }
        }

        // Overlay Real-Time Push Alerts Banner View
        AnimatedVisibility(
            visible = activePushAlerts.isNotEmpty(),
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            if (activePushAlerts.isNotEmpty()) {
                val firstAlert = activePushAlerts.first()
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFD32F2F)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.NotificationsActive,
                                contentDescription = "Push",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                              )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "EDJ MÉTÉO • ALERTE IMMÉDIATE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White.copy(alpha = 0.85f),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = firstAlert,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.dismissPushAlert(firstAlert) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Fermer", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
