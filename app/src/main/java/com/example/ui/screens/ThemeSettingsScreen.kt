package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.WeatherViewModel
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    var customUriInput by remember { mutableStateOf("") }
    var showCustomUriDialog by remember { mutableStateOf(false) }

    val presetColors = listOf(
        Pair("Bleu Météo", "#0288D1"),
        Pair("Vert Émeraude", "#2E7D32"),
        Pair("Orange Chaud", "#E65100"),
        Pair("Rose Fuchsia", "#C2185B"),
        Pair("Violet Royal", "#673AB7"),
        Pair("Océan Indigo", "#1A237E"),
        Pair("Sable d'Or", "#FFB300")
    )

    val backdropPresets = listOf(
        Pair("Arrière-plan Dynamique", null), // null represents automatic weather matching
        Pair("Paris Ville Lumière", "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=600&q=80"),
        Pair("Alpes Enneigées", "https://images.unsplash.com/photo-1483058712412-474574136989?auto=format&fit=crop&w=600&q=80"),
        Pair("Plage de la Côte d'Azur", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80"),
        Pair("Bretagne Brumeuse", "https://images.unsplash.com/photo-1518005020951-eccb494ad742?auto=format&fit=crop&w=600&q=80")
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Personnaliser l'Application", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Theme Mode (Light/Dark/System)
            item {
                Text(
                    text = "Mode d'affichage",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.updateThemeMode("SYSTEM") }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.SettingsSystemDaydream, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Système par défaut", fontSize = 15.sp)
                            }
                            RadioButton(selected = settings.themeMode == "SYSTEM", onClick = { viewModel.updateThemeMode("SYSTEM") })
                        }
                        HorizontalDivider()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.updateThemeMode("LIGHT") }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LightMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Mode Clair constant", fontSize = 15.sp)
                            }
                            RadioButton(selected = settings.themeMode == "LIGHT", onClick = { viewModel.updateThemeMode("LIGHT") })
                        }
                        HorizontalDivider()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.updateThemeMode("DARK") }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Mode Sombre constant", fontSize = 15.sp)
                            }
                            RadioButton(selected = settings.themeMode == "DARK", onClick = { viewModel.updateThemeMode("DARK") })
                        }
                    }
                }
            }

            // Colors Configurator
            item {
                Text(
                    text = "Couleurs de l'Accent principal",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Sélectionnez une palette de couleurs dynamique à appliquer à l'ensemble du thème graphique :",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            presetColors.forEach { (name, hex) ->
                                val colorObj = parseHexColor(hex)
                                val isSelected = settings.primaryColorHex.lowercase() == hex.lowercase()

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colorObj)
                                        .border(
                                            width = if (isSelected) 3.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            viewModel.updatePrimaryColor(hex)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "Sélectionné",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Backdrop Wallpaper Configurator
            item {
                Text(
                    text = "Fond d'écran et Image de couverture",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    backdropPresets.forEach { (label, uri) ->
                        val isSelected = settings.backgroundImageUri == uri

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.updateCustomBackground(uri) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Thumbnail
                                if (uri == null) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.secondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.CloudSync, contentDescription = null, tint = Color.White)
                                    }
                                } else {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = label,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = if (uri == null) "Change selon le climat réel" else "Arrière-plan photo statique",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                RadioButton(selected = isSelected, onClick = { viewModel.updateCustomBackground(uri) })
                            }
                        }
                    }

                    // Button to add custom URL
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCustomUriDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Importer votre propre média URL", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
        }

        // Custom URL Import Dialog
        if (showCustomUriDialog) {
            AlertDialog(
                onDismissRequest = { showCustomUriDialog = false },
                title = { Text("Importer un fichier image") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Saisissez le lien URL d'une photo de votre galerie ou d'internet pour l'utiliser comme fond d'écran météo personnalisé :",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = customUriInput,
                            onValueChange = { customUriInput = it },
                            label = { Text("URL de la photo (.jpg, .png)") },
                            placeholder = { Text("https://example.com/maphoto.jpg") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (customUriInput.trim().isNotEmpty()) {
                                viewModel.updateCustomBackground(customUriInput.trim())
                            }
                            showCustomUriDialog = false
                        }
                    ) {
                        Text("Appliquer")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomUriDialog = false }) {
                        Text("Météo d'Origine")
                    }
                }
            )
        }
    }
}
