package com.kisansathi.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.ui.components.FeatureCard
import com.kisansathi.app.ui.components.FloatingVoiceButton
import com.kisansathi.app.ui.navigation.Screen
import com.kisansathi.app.ui.theme.*

data class FeatureItem(
    val emoji: String,
    val title: String,
    val titleHindi: String,
    val description: String,
    val descriptionHindi: String,
    val route: String,
    val gradientColors: List<Color>
)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit
) {
    // Demo flow: 3 core screens only
    val heroFeature = remember {
        FeatureItem("📷", "FasalDoc", "फसलडॉक", "AI Plant Disease Scanner — Scan a leaf, get instant diagnosis + remedy in Hindi", "AI पौधा रोग स्कैनर — पत्ती स्कैन करें, हिंदी में तुरंत निदान + उपचार पाएं", Screen.FasalDoc.route, listOf(Color(0xFFE91E63), Color(0xFFF48FB1)))
    }
    val supportingFeatures = remember {
        listOf(
            FeatureItem("🌦", "Weather", "मौसम", "7-day forecast & alerts", "7 दिन का पूर्वानुमान", Screen.Weather.route, listOf(RainyBlue, Color(0xFF90CAF9))),
            FeatureItem("⚠️", "Crop Risk", "फसल जोखिम", "Risk score for your crop", "फसल जोखिम स्कोर", Screen.CropRisk.route, listOf(WarningOrange, Color(0xFFFFCC80))),
        )
    }

    var isHindi by remember { mutableStateOf(false) }
    var isVoiceListening by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryGreen, PrimaryGreenDark)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isHindi) "नमस्ते किसान 👨‍🌾" else "Namaste Kisan 👨‍🌾",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(SecondaryGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHindi) "अंतिम सिंक: आज" else "Last synced: Today",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // Language toggle
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { isHindi = !isHindi },
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = if (isHindi) "EN" else "हिं",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        QuickStatItem(
                            emoji = "🌡",
                            value = "38°C",
                            label = if (isHindi) "तापमान" else "Temp"
                        )
                        QuickStatItem(
                            emoji = "💧",
                            value = "45%",
                            label = if (isHindi) "नमी" else "Humidity"
                        )
                        QuickStatItem(
                            emoji = "🌾",
                            value = "₹2,183",
                            label = if (isHindi) "धान" else "Rice"
                        )
                    }
                }
            }

            // Section header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "सुविधाएं" else "Features",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreenDark
                )
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onNavigate(Screen.Settings.route) },
                    color = SurfaceVariantLight,
                    shape = CircleShape
                ) {
                    Text(
                        text = "⚙️",
                        modifier = Modifier.padding(10.dp),
                        fontSize = 22.sp
                    )
                }
            }

            // Hero feature card — FasalDoc
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                FeatureCard(
                    emoji = heroFeature.emoji,
                    title = if (isHindi) heroFeature.titleHindi else heroFeature.title,
                    description = if (isHindi) heroFeature.descriptionHindi else heroFeature.description,
                    gradientColors = heroFeature.gradientColors,
                    onClick = { onNavigate(heroFeature.route) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Supporting features row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    supportingFeatures.forEach { feature ->
                        FeatureCard(
                            emoji = feature.emoji,
                            title = if (isHindi) feature.titleHindi else feature.title,
                            description = if (isHindi) feature.descriptionHindi else feature.description,
                            gradientColors = feature.gradientColors,
                            onClick = { onNavigate(feature.route) },
                            modifier = Modifier
                                .weight(1f)
                                .height(110.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Floating voice button
        FloatingVoiceButton(
            isListening = isVoiceListening,
            onClick = { isVoiceListening = !isVoiceListening },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun QuickStatItem(
    emoji: String,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}
