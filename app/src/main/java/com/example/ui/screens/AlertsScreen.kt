package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomAlert
import com.example.ui.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val alertsList by viewModel.alerts.collectAsState()
    var showAddAlertDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Alertes & Vigilance", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddAlertDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.NotificationAdd, contentDescription = "Configurer une alerte")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Simulated Vigilance Card (like Météo France official warnings)
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFF9800).copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = "Alerte Météo France",
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Météo France - Vigilance active",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFE65100)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Votre région d'alerte actuelle (${viewModel.currentCity.name}) fait l'objet de surveillances automatiques en temps réel. Notre application simule les push extrêmes et canicules.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Simulated trigger test actions
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Simulateur d'Alerte Push",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Testez instantanément les bannières push interactives d'alertes géolocalisées.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    // Manually force simulated alerts triggering
                                    viewModel.addAlert("TOUGH_HEAT", 15.0) // guarantees trigger if temp >= 15
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Lancer Test", fontSize = 11.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.activePushAlerts.value = listOf(
                                        "🔴 ALERTE MÉTÉO FRANCE (Simulée) : Vigilance Rouge Orages violents sur la région Occitanie. Mettez-vous à l'abri !"
                                    )
                                },
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Text("Vigilance Rouge", fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Rules header
            item {
                Text(
                    text = "Vos alertes personnalisées pour ${viewModel.currentCity.name}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (alertsList.none { it.cityName.lowercase() == viewModel.currentCity.name.lowercase() }) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.NotificationsNone,
                            contentDescription = "Aucune alerte active",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Aucune règle personnalisée pour cette ville.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { showAddAlertDialog = true }) {
                            Text("Ajouter une alerte maintenant")
                        }
                    }
                }
            } else {
                items(alertsList.filter { it.cityName.lowercase() == viewModel.currentCity.name.lowercase() }) { alert ->
                    AlertItemCard(
                        alert = alert,
                        onToggle = { viewModel.toggleAlert(alert) },
                        onDelete = { viewModel.deleteAlert(alert) }
                    )
                }
            }
        }

        // Add Alert Dialog builder
        if (showAddAlertDialog) {
            AddAlertDialog(
                onDismiss = { showAddAlertDialog = false },
                onConfirm = { type, threshold ->
                    viewModel.addAlert(type, threshold)
                    showAddAlertDialog = false
                }
            )
        }
    }
}

@Composable
fun AlertItemCard(
    alert: CustomAlert,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val title = when (alert.alertType) {
        "TOUGH_HEAT" -> "Canicule / Chaleur"
        "DEEP_COLD" -> "Grand Froid / Gel"
        "HEAVY_RAIN" -> "Pluie torrentielle"
        "STRONG_WIND" -> "Vent violent / Tempête"
        else -> "Alerte Météo"
    }

    val icon = when (alert.alertType) {
        "TOUGH_HEAT" -> Icons.Filled.WbSunny
        "DEEP_COLD" -> Icons.Filled.AcUnit
        "HEAVY_RAIN" -> Icons.Filled.WaterDrop
        "STRONG_WIND" -> Icons.Filled.Air
        else -> Icons.Filled.Notifications
    }

    val tintColor = when (alert.alertType) {
        "TOUGH_HEAT" -> Color(0xFFFF5722)
        "DEEP_COLD" -> Color(0xFF03A9F4)
        "HEAVY_RAIN" -> Color(0xFF3F51B5)
        "STRONG_WIND" -> Color(0xFF607D8B)
        else -> MaterialTheme.colorScheme.primary
    }

    val suffix = when (alert.alertType) {
        "TOUGH_HEAT", "DEEP_COLD" -> "°C"
        "HEAVY_RAIN" -> " mm"
        "STRONG_WIND" -> " km/h"
        else -> ""
    }

    val conditionText = when (alert.alertType) {
        "TOUGH_HEAT" -> "Alerter si la température atteint ou dépasse :"
        "DEEP_COLD" -> "Alerter si la température descend sous :"
        "HEAVY_RAIN" -> "Alerter si les précipitations dépassent :"
        "STRONG_WIND" -> "Alerter si les rafales soufflent au-dessus de :"
        else -> "Alerter sous condition :"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = tintColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = tintColor)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("$conditionText ${alert.threshold.toInt()}$suffix", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = alert.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = tintColor,
                        checkedTrackColor = tintColor.copy(alpha = 0.3f)
                    )
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AddAlertDialog(
    onDismiss: () -> Unit,
    onConfirm: (type: String, threshold: Double) -> Unit
) {
    var selectedType by remember { mutableStateOf("TOUGH_HEAT") }
    var thresholdVal by remember { mutableStateOf("") }

    val types = listOf(
        Pair("Chaleur / Canicule", "TOUGH_HEAT"),
        Pair("Gel / Grand Froid", "DEEP_COLD"),
        Pair("Pluie Torrentielle", "HEAVY_RAIN"),
        Pair("Rafales de Vent", "STRONG_WIND")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouvelle Alerte Personnalisée") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Définissez un seuil pour être avertis instantanément par push locales.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Select Type
                Column {
                    Text("Type de risque :", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    types.forEach { (label, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedType = value }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedType == value,
                                onClick = { selectedType = value }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 14.sp)
                        }
                    }
                }

                // Threshold value
                val labelText = when (selectedType) {
                    "TOUGH_HEAT" -> "Seuil de température maximale (°C)"
                    "DEEP_COLD" -> "Seuil de température minimale (°C)"
                    "HEAVY_RAIN" -> "Seuil de précipitations (mm)"
                    "STRONG_WIND" -> "Seuil de vitesse du vent (km/h)"
                    else -> "Seuil"
                }

                val placeholderText = when (selectedType) {
                    "TOUGH_HEAT" -> "Ex: 28"
                    "DEEP_COLD" -> "Ex: -2"
                    "HEAVY_RAIN" -> "Ex: 15"
                    "STRONG_WIND" -> "Ex: 50"
                    else -> "Ex: 10"
                }

                OutlinedTextField(
                    value = thresholdVal,
                    onValueChange = { thresholdVal = it },
                    label = { Text(labelText) },
                    placeholder = { Text(placeholderText) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val threshold = thresholdVal.toDoubleOrNull() ?: when (selectedType) {
                        "TOUGH_HEAT" -> 30.0
                        "DEEP_COLD" -> 0.0
                        "HEAVY_RAIN" -> 10.0
                        "STRONG_WIND" -> 45.0
                        else -> 10.0
                    }
                    onConfirm(selectedType, threshold)
                }
            ) {
                Text("Enregistrer l'alerte")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
