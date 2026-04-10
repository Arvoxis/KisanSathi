package com.kisansathi.app.ui.screens.fasalplanner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.KisanSathiApp
import com.kisansathi.app.data.repository.CropRepository
import com.kisansathi.app.domain.model.Crop
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*

@Composable
fun FasalPlannerScreen(onBack: () -> Unit) {
    val repository = remember { CropRepository(KisanSathiApp.instance.database) }
    val allCrops by repository.getAllCrops().collectAsState(initial = emptyList())
    var selectedCropIndices by remember { mutableStateOf(setOf(0, 1, 2)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        KisanTopBar(title = "💰 Fasal Planner", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Crop selector
            SectionHeader(title = "Select Crops to Compare", emoji = "🔄")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allCrops.forEachIndexed { index, crop ->
                    val isSelected = selectedCropIndices.contains(index)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedCropIndices = if (isSelected) {
                                    if (selectedCropIndices.size > 2) {
                                        selectedCropIndices - index
                                    } else selectedCropIndices
                                } else {
                                    if (selectedCropIndices.size < 3) {
                                        selectedCropIndices + index
                                    } else selectedCropIndices
                                }
                            },
                        color = if (isSelected) PrimaryGreen else Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = if (!isSelected) BorderStroke(1.dp, SecondaryGreen) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(crop.iconEmoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = crop.name,
                                fontSize = 14.sp,
                                color = if (isSelected) Color.White else PrimaryGreenDark,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Select 2-3 crops to compare",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Comparison cards
            val selectedCrops = selectedCropIndices
                .filter { it < allCrops.size }
                .map { allCrops[it] }

            if (selectedCrops.size >= 2) {
                // Side-by-side comparison
                SectionHeader(title = "Comparison", emoji = "📊")
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    selectedCrops.forEach { crop ->
                        ComparisonCard(
                            crop = crop,
                            modifier = Modifier.width(180.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Detailed comparison table
                SectionHeader(title = "Detailed Comparison", emoji = "📋")
                Spacer(modifier = Modifier.height(12.dp))

                ComparisonTable(crops = selectedCrops)

                Spacer(modifier = Modifier.height(24.dp))

                // Verdict
                val bestCrop = selectedCrops.maxByOrNull {
                    when (it.riskLevel) {
                        com.kisansathi.app.domain.model.RiskLevel.LOW -> 3
                        com.kisansathi.app.domain.model.RiskLevel.MODERATE -> 2
                        com.kisansathi.app.domain.model.RiskLevel.HIGH -> 1
                    }
                }

                if (bestCrop != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.1f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🏆", fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Recommended: ${bestCrop.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = "Best balance of profit and risk",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonCard(crop: Crop, modifier: Modifier = Modifier) {
    val riskColor = when (crop.riskLevel) {
        com.kisansathi.app.domain.model.RiskLevel.LOW -> RiskLow
        com.kisansathi.app.domain.model.RiskLevel.MODERATE -> RiskModerate
        com.kisansathi.app.domain.model.RiskLevel.HIGH -> RiskHigh
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(crop.iconEmoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = crop.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreenDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = crop.nameHindi,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SecondaryGreenLight)
            Spacer(modifier = Modifier.height(12.dp))

            ComparisonItem(label = "Cost", value = crop.costPerAcre)
            ComparisonItem(label = "Yield", value = crop.expectedYieldPerAcre)
            ComparisonItem(label = "Price", value = crop.sellingPricePerQuintal)
            ComparisonItem(label = "Profit", value = crop.profitEstimate, valueColor = SuccessGreen)

            Spacer(modifier = Modifier.height(8.dp))
            StatusChip(text = crop.riskLevel.displayName, color = riskColor)
        }
    }
}

@Composable
private fun ComparisonItem(
    label: String,
    value: String,
    valueColor: Color = OnBackgroundLight
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun ComparisonTable(crops: List<Crop>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val attributes = listOf(
                "Season" to crops.map { it.season.displayName },
                "Cost/Acre" to crops.map { it.costPerAcre },
                "Yield/Acre" to crops.map { it.expectedYieldPerAcre },
                "Selling Price" to crops.map { it.sellingPricePerQuintal },
                "Profit" to crops.map { it.profitEstimate },
                "Water" to crops.map { it.waterRequirement.displayName },
                "Growing Days" to crops.map { "${it.growingDays}" },
                "Risk" to crops.map { it.riskLevel.displayName }
            )

            // Header
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Attribute",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreenDark
                )
                crops.forEach { crop ->
                    Text(
                        text = "${crop.iconEmoji} ${crop.name}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreenDark,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = SecondaryGreenLight)
            Spacer(modifier = Modifier.height(8.dp))

            attributes.forEach { (label, values) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    values.forEach { value ->
                        Text(
                            text = value,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = OnBackgroundLight,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                HorizontalDivider(color = SecondaryGreenLight.copy(alpha = 0.5f))
            }
        }
    }
}
