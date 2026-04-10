package com.kisansathi.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
    val features = remember {
        listOf(
            FeatureItem("🌱", "Smart Crop", "स्मार्ट फसल", "Get crop suggestions", "फसल सुझाव पाएं", Screen.CropSuggestion.route, listOf(PrimaryGreen, PrimaryGreenLight)),
            FeatureItem("🌦", "Weather", "मौसम", "7-day forecast", "7 दिन का पूर्वानुमान", Screen.Weather.route, listOf(RainyBlue, Color(0xFF90CAF9))),
            FeatureItem("📈", "Market", "बाज़ार", "Crop prices today", "आज की फसल कीमतें", Screen.Market.route, listOf(AccentYellow, AccentYellowLight)),
            FeatureItem("🏛", "Govt Schemes", "सरकारी योजनाएं", "Benefits & subsidies", "लाभ और सब्सिडी", Screen.GovtSchemes.route, listOf(Color(0xFF5C6BC0), Color(0xFF9FA8DA))),
            FeatureItem("⚠️", "Crop Risk", "फसल जोखिम", "Risk assessment", "जोखिम मूल्यांकन", Screen.CropRisk.route, listOf(WarningOrange, Color(0xFFFFCC80))),
            FeatureItem("💰", "Fasal Planner", "फसल प्लानर", "Compare crops", "फसलों की तुलना", Screen.FasalPlanner.route, listOf(SuccessGreen, SecondaryGreen)),
            FeatureItem("📷", "FasalDoc", "फसलडॉक", "Scan plant disease", "पौधे की बीमारी स्कैन", Screen.FasalDoc.route, listOf(Color(0xFFE91E63), Color(0xFFF48FB1))),
            FeatureItem("🎤", "Kisan Sahayak", "किसान सहायक", "AI Chatbot", "AI चैटबॉट", Screen.Chatbot.route, listOf(Color(0xFF00BCD4), Color(0xFF80DEEA)))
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

            // Settings gear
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

            // Feature grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(features) { feature ->
                    FeatureCard(
                        emoji = feature.emoji,
                        title = if (isHindi) feature.titleHindi else feature.title,
                        description = if (isHindi) feature.descriptionHindi else feature.description,
                        gradientColors = feature.gradientColors,
                        onClick = { onNavigate(feature.route) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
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
