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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import coil.compose.AsyncImage
import com.example.data.local.WeatherReport
import com.example.ui.WeatherViewModel
import com.example.ui.components.WeatherHelper
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val reports by viewModel.reports.collectAsState()
    var showReportDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Communauté EDJ Météo", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showReportDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Signaler les conditions locales")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (reports.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.People,
                        contentDescription = "Pas de rapports",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Soyez le premier à signaler !",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Les prévisions officielles divergent dans votre quartier ? Signalez les conditions réelles pour informer les autres citoyens !",
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { showReportDialog = true }) {
                        Text("Signaler maintenant")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Info,
                                    contentDescription = "Guide",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Les signalements communautaires permettent de valider localement les prévisions météo.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    items(reports) { report ->
                        ReportItemCard(report = report, onDelete = { viewModel.deleteReport(report) })
                    }
                }
            }

            // Report Builder Dialog
            if (showReportDialog) {
                ReportDialog(
                    currentCityName = viewModel.currentCity.name,
                    onDismiss = { showReportDialog = false },
                    onConfirm = { name, condition, desc, presetPhoto ->
                        viewModel.submitReport(
                            name = name,
                            condition = condition,
                            temp = 0.0,
                            details = desc,
                            imageUri = presetPhoto
                        )
                        showReportDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun ReportItemCard(
    report: WeatherReport,
    onDelete: () -> Unit
) {
    val dateString = try {
        val sdf = SimpleDateFormat("HH:mm - dd MMM", Locale.FRANCE)
        sdf.format(Date(report.timestamp))
    } catch (e: Exception) {
        "Récemment"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header with reporter and city name
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = "Reporter icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(report.reporterName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${report.cityName} • $dateString", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                }
            }

            // Photo if provided
            if (!report.imageUri.isNullOrEmpty()) {
                AsyncImage(
                    model = report.imageUri,
                    contentDescription = "Photo météo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }

            // Body
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    val conditionList = report.condition.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    conditionList.forEach { cond ->
                        val icon = when (cond) {
                            "Ensoleillé" -> Icons.Filled.WbSunny
                            "Nuageux" -> Icons.Filled.Cloud
                            "Pluvieux" -> Icons.Filled.WaterDrop
                            "Enneigé" -> Icons.Filled.AcUnit
                            "Orageux" -> Icons.Filled.FlashOn
                            "Venté" -> Icons.Filled.Air
                            "Brouillard" -> Icons.Filled.BlurOn
                            else -> Icons.Filled.WbCloudy
                        }
                        val tintColor = when (cond) {
                            "Ensoleillé" -> Color(0xFFFBC02D)
                            "Nuageux" -> Color(0xFF90A4AE)
                            "Pluvieux" -> Color(0xFF29B6F6)
                            "Enneigé" -> Color(0xFF4DD0E1)
                            "Orageux" -> Color(0xFF7E57C2)
                            "Venté" -> Color(0xFF26A69A)
                            "Brouillard" -> Color(0xFFB0BEC5)
                            else -> MaterialTheme.colorScheme.primary
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text(cond) },
                            leadingIcon = {
                                Icon(
                                    icon,
                                    contentDescription = cond,
                                    tint = tintColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }

                if (report.details.isNotEmpty()) {
                    Text(
                        text = report.details,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun ReportDialog(
    currentCityName: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, condition: String, desc: String, photoUri: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedConditions by remember { mutableStateOf(setOf("Ensoleillé")) }
    var selectedPhotoPreset by remember { mutableStateOf<String?>(null) }

    val photoPresets = listOf(
        Pair("Grand Soleil", "https://images.unsplash.com/photo-1504608524841-42fe6f032b4b?auto=format&fit=crop&w=500&q=80"),
        Pair("Forte Tempête", "https://images.unsplash.com/photo-1534088568595-a066f410bcda?auto=format&fit=crop&w=500&q=80"),
        Pair("Brume Mystique", "https://images.unsplash.com/photo-1465447142348-e9952c393450?auto=format&fit=crop&w=500&q=80"),
        Pair("Neige Pure", "https://images.unsplash.com/photo-1483664852095-d6cc6870702d?auto=format&fit=crop&w=500&q=80")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Signaler la météo locale") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Veuillez spécifier les écarts constatés par rapport aux stations météo à $currentCityName :",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Votre Nom") },
                        placeholder = { Text("Ex: Enguerrand") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    Text("Conditions observées (plusieurs possibles) :", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    val conditions = listOf("Ensoleillé", "Nuageux", "Pluvieux", "Enneigé", "Orageux", "Venté", "Brouillard")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        conditions.forEach { cond ->
                            val isSelected = selectedConditions.contains(cond)
                            val icon = when (cond) {
                                "Ensoleillé" -> Icons.Filled.WbSunny
                                "Nuageux" -> Icons.Filled.Cloud
                                "Pluvieux" -> Icons.Filled.WaterDrop
                                "Enneigé" -> Icons.Filled.AcUnit
                                "Orageux" -> Icons.Filled.FlashOn
                                "Venté" -> Icons.Filled.Air
                                "Brouillard" -> Icons.Filled.BlurOn
                                else -> Icons.Filled.WbCloudy
                            }
                            val tintColor = when (cond) {
                                "Ensoleillé" -> Color(0xFFFBC02D)
                                "Nuageux" -> Color(0xFF90A4AE)
                                "Pluvieux" -> Color(0xFF29B6F6)
                                "Enneigé" -> Color(0xFF4DD0E1)
                                "Orageux" -> Color(0xFF7E57C2)
                                "Venté" -> Color(0xFF26A69A)
                                "Brouillard" -> Color(0xFFB0BEC5)
                                else -> MaterialTheme.colorScheme.primary
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedConditions = if (isSelected) {
                                        if (selectedConditions.size > 1) {
                                            selectedConditions - cond
                                        } else {
                                            selectedConditions
                                        }
                                    } else {
                                        selectedConditions + cond
                                    }
                                },
                                label = { Text(cond, fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(
                                        icon,
                                        contentDescription = cond,
                                        tint = if (isSelected) tintColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Commentaires / Détails") },
                        placeholder = { Text("Ex: Fort brouillard non mentionné...") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }

                // Preset camera files for incredible simulator fidelity
                item {
                    Text("Ajouter une illustration météo :", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        photoPresets.forEach { (label, url) ->
                            val isChosen = selectedPhotoPreset == url
                            Button(
                                onClick = { selectedPhotoPreset = if (isChosen) null else url },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = if (isChosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(label, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalName = if (name.trim().isEmpty()) "Utilisateur" else name
                    val conditionString = selectedConditions.joinToString(",")
                    onConfirm(finalName, conditionString, desc, selectedPhotoPreset)
                }
            ) {
                Text("Poster le signalement")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
