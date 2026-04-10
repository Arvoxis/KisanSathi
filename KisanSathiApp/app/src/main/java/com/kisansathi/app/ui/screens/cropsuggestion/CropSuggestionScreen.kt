package com.kisansathi.app.ui.screens.cropsuggestion

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.KisanSathiApp
import com.kisansathi.app.data.repository.CropRepository
import com.kisansathi.app.domain.model.*
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*

@Composable
fun CropSuggestionScreen(onBack: () -> Unit) {
    val repository = remember { CropRepository(KisanSathiApp.instance.database) }
    val allCrops by repository.getAllCrops().collectAsState(initial = emptyList())

    var selectedSeason by remember { mutableStateOf<Season?>(null) }
    var landSize by remember { mutableStateOf("") }
    var showResults by remember { mutableStateOf(false) }
    var location by remember { mutableStateOf("Lucknow, UP") }

    val filteredCrops = remember(selectedSeason, allCrops) {
        if (selectedSeason != null) {
            allCrops.filter { it.season == selectedSeason }.take(3)
        } else {
            allCrops.take(3)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        KisanTopBar(title = "🌱 Smart Crop Suggestion", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 20.dp)
        ) {
            // Input Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionHeader(title = "Enter Details", emoji = "📝")
                        Spacer(modifier = Modifier.height(12.dp))

                        // Location
                        Text("📍 Location", style = MaterialTheme.typography.labelLarge, color = PrimaryGreenDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = SecondaryGreen
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Season selection
                        Text("🗓 Season", style = MaterialTheme.typography.labelLarge, color = PrimaryGreenDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Season.entries.forEach { season ->
                                val isSelected = selectedSeason == season
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedSeason = season },
                                    color = if (isSelected) PrimaryGreen else Color.White,
                                    shape = RoundedCornerShape(12.dp),
                                    border = if (!isSelected) {
                                        BorderStroke(1.dp, SecondaryGreen)
                                    } else null
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = season.displayName,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else PrimaryGreenDark,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = season.displayNameHindi,
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Land size
                        Text("📐 Land Size (acres)", style = MaterialTheme.typography.labelLarge, color = PrimaryGreenDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = landSize,
                            onValueChange = { landSize = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("e.g., 2.5") },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = SecondaryGreen
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Submit button
                        Button(
                            onClick = { showResults = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text(
                                text = "🔍 Get Suggestions",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }

            // Results
            if (showResults && filteredCrops.isNotEmpty()) {
                item {
                    SectionHeader(title = "Top Recommendations", emoji = "🏆")
                }

                items(filteredCrops) { crop ->
                    CropRecommendationCard(crop = crop)
                }
            }
        }
    }
}

@Composable
private fun CropRecommendationCard(crop: Crop) {
    val riskColor = when (crop.riskLevel) {
        RiskLevel.LOW -> RiskLow
        RiskLevel.MODERATE -> RiskModerate
        RiskLevel.HIGH -> RiskHigh
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(crop.iconEmoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = crop.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreenDark
                        )
                        Text(
                            text = crop.nameHindi,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                StatusChip(
                    text = crop.riskLevel.displayName,
                    color = riskColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SecondaryGreenLight, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(label = "📊 Expected Yield", value = crop.expectedYieldPerAcre)
            InfoRow(label = "💰 Profit Estimate", value = crop.profitEstimate, valueColor = SuccessGreen)
            InfoRow(label = "💧 Water Requirement", value = crop.waterRequirement.displayName)
            InfoRow(label = "⏱ Growing Days", value = "${crop.growingDays} days")
            InfoRow(label = "🌿 Season", value = crop.season.displayName)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = crop.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
