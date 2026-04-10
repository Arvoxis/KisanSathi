package com.kisansathi.app.ui.screens.croprisk

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.domain.model.CropRisk
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*

@Composable
fun CropRiskScreen(onBack: () -> Unit) {
    // Demo crop risk data
    val cropRisk = remember {
        CropRisk(
            overallScore = 42,
            weatherRisk = 65,
            marketRisk = 35,
            pestRisk = 48,
            soilRisk = 20,
            cropName = "Rice (Kharif)",
            cropNameHindi = "धान (खरीफ)"
        )
    }

    val selectedCrops = remember {
        listOf("Rice", "Wheat", "Cotton", "Soybean")
    }
    var selectedCrop by remember { mutableStateOf(0) }

    val riskData = remember {
        listOf(
            CropRisk(42, 65, 35, 48, 20, "Rice (Kharif)", "धान (खरीफ)"),
            CropRisk(28, 30, 25, 35, 22, "Wheat (Rabi)", "गेहूं (रबी)"),
            CropRisk(58, 45, 70, 55, 62, "Cotton (Kharif)", "कपास (खरीफ)"),
            CropRisk(45, 40, 55, 42, 43, "Soybean (Kharif)", "सोयाबीन (खरीफ)")
        )
    }

    val currentRisk = riskData[selectedCrop]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        KisanTopBar(title = "⚠️ Crop Risk Score", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Crop selector
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    selectedCrops.forEachIndexed { index, crop ->
                        FilterChip(
                            selected = selectedCrop == index,
                            onClick = { selectedCrop = index },
                            label = { Text(crop, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main gauge
            RiskGauge(
                score = currentRisk.overallScore,
                label = currentRisk.cropName,
                size = 220
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = currentRisk.cropNameHindi,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Breakdown card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    SectionHeader(title = "Risk Breakdown", emoji = "📊")
                    Spacer(modifier = Modifier.height(16.dp))

                    RiskBreakdownBar(label = "🌦 Weather Risk", score = currentRisk.weatherRisk)
                    Spacer(modifier = Modifier.height(16.dp))

                    RiskBreakdownBar(label = "📈 Market Risk", score = currentRisk.marketRisk)
                    Spacer(modifier = Modifier.height(16.dp))

                    RiskBreakdownBar(label = "🐛 Pest Risk", score = currentRisk.pestRisk)
                    Spacer(modifier = Modifier.height(16.dp))

                    RiskBreakdownBar(label = "🧪 Soil Risk", score = currentRisk.soilRisk)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Recommendations
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SectionHeader(title = "Recommendations", emoji = "💡")
                    Spacer(modifier = Modifier.height(8.dp))

                    val recommendations = when {
                        currentRisk.overallScore > 60 -> listOf(
                            "Consider diversifying crops to reduce risk",
                            "Apply preventive pest management",
                            "Monitor weather closely for next 7 days",
                            "Ensure adequate irrigation backup"
                        )
                        currentRisk.overallScore > 30 -> listOf(
                            "Monitor weather alerts regularly",
                            "Keep pest control supplies ready",
                            "Check market prices before harvesting",
                            "Maintain soil health with organic inputs"
                        )
                        else -> listOf(
                            "Current conditions are favorable",
                            "Continue regular crop monitoring",
                            "Follow standard farming practices",
                            "Good time for planning next season"
                        )
                    }

                    recommendations.forEach { rec ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("✅ ", fontSize = 14.sp)
                            Text(
                                text = rec,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnBackgroundLight
                            )
                        }
                    }
                }
            }
        }
    }
}
