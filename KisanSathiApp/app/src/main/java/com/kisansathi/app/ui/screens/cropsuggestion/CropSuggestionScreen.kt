package com.kisansathi.app.ui.screens.cropsuggestion

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.ml.CropSuggestionEngine
import com.kisansathi.app.domain.model.*
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ── Hardcoded crop details for all 22 model output classes ───────────────────

private data class CropDetails(
    val nameHindi: String,
    val season: Season,
    val emoji: String,
    val yieldPerAcre: String,
    val profitEstimate: String,
    val water: WaterLevel,
    val growingDays: Int,
    val description: String
)

private val CROP_DB: Map<String, CropDetails> = mapOf(
    "apple"       to CropDetails("सेब",       Season.RABI,  "🍎", "8-10 t/acre",       "₹2.5-3.5 lakh", WaterLevel.HIGH,   120, "Cool-climate fruit, ideal for hilly regions"),
    "banana"      to CropDetails("केला",       Season.KHARIF,"🍌", "20-25 t/acre",      "₹1.5-2 lakh",   WaterLevel.HIGH,   365, "Tropical perennial fruit"),
    "blackgram"   to CropDetails("उड़द",       Season.KHARIF,"🫘", "4-6 q/acre",        "₹35-45K",       WaterLevel.LOW,     70, "Protein-rich kharif pulse"),
    "chickpea"    to CropDetails("चना",        Season.RABI,  "🫛", "5-8 q/acre",        "₹30-45K",       WaterLevel.LOW,    100, "Important rabi pulse"),
    "coconut"     to CropDetails("नारियल",     Season.KHARIF,"🥥", "80-100 nuts/tree/yr","₹1.5-2 lakh",  WaterLevel.HIGH,   365, "Perennial tropical plantation"),
    "coffee"      to CropDetails("कॉफी",       Season.KHARIF,"☕", "3-4 q/acre",        "₹2-3 lakh",     WaterLevel.HIGH,   365, "Highland plantation crop"),
    "cotton"      to CropDetails("कपास",       Season.KHARIF,"🌸", "12-15 q/acre",      "₹60-80K",       WaterLevel.MEDIUM, 160, "Major cash crop of Maharashtra"),
    "grapes"      to CropDetails("अंगूर",      Season.RABI,  "🍇", "5-8 t/acre",        "₹2-4 lakh",     WaterLevel.HIGH,   120, "High-value horticultural crop"),
    "jute"        to CropDetails("जूट",        Season.KHARIF,"🌿", "8-10 q/acre",       "₹25-35K",       WaterLevel.HIGH,   100, "Natural fiber crop"),
    "kidneybeans" to CropDetails("राजमा",      Season.RABI,  "🫘", "5-7 q/acre",        "₹40-55K",       WaterLevel.MEDIUM,  90, "Nutritious bean crop"),
    "lentil"      to CropDetails("मसूर",       Season.RABI,  "🫛", "4-6 q/acre",        "₹30-40K",       WaterLevel.LOW,    110, "Important rabi pulse"),
    "maize"       to CropDetails("मक्का",      Season.KHARIF,"🌽", "20-25 q/acre",      "₹35-50K",       WaterLevel.MEDIUM,  90, "Versatile cereal crop"),
    "mango"       to CropDetails("आम",         Season.ZAID,  "🥭", "40-50 kg/tree",     "₹1.5-2.5 lakh", WaterLevel.MEDIUM, 365, "King of fruits, perennial"),
    "mothbeans"   to CropDetails("मोठ",        Season.KHARIF,"🫘", "3-5 q/acre",        "₹25-35K",       WaterLevel.LOW,     75, "Drought-tolerant pulse"),
    "mungbean"    to CropDetails("मूंग",       Season.ZAID,  "🫛", "4-6 q/acre",        "₹35-45K",       WaterLevel.LOW,     65, "Short-duration summer pulse"),
    "muskmelon"   to CropDetails("खरबूजा",     Season.ZAID,  "🍈", "60-80 q/acre",      "₹40-60K",       WaterLevel.MEDIUM,  80, "Popular summer fruit"),
    "orange"      to CropDetails("संतरा",      Season.RABI,  "🍊", "80-100 boxes/acre", "₹1-1.5 lakh",   WaterLevel.MEDIUM, 365, "Nagpur is famous for oranges"),
    "papaya"      to CropDetails("पपीता",      Season.KHARIF,"🍈", "100-150 q/acre",    "₹80K-1.2 lakh", WaterLevel.MEDIUM, 240, "Fast-growing fruit crop"),
    "pigeonpeas"  to CropDetails("अरहर/तुअर",  Season.KHARIF,"🫛", "6-8 q/acre",        "₹45-60K",       WaterLevel.LOW,    150, "Major kharif pulse"),
    "pomegranate" to CropDetails("अनार",       Season.KHARIF,"🫐", "40-60 kg/tree",     "₹2-3 lakh",     WaterLevel.LOW,    365, "Drought-tolerant orchard crop"),
    "rice"        to CropDetails("धान",        Season.KHARIF,"🍚", "20-25 q/acre",      "₹50-65K",       WaterLevel.HIGH,   120, "Staple food crop of India"),
    "watermelon"  to CropDetails("तरबूज",      Season.ZAID,  "🍉", "80-100 q/acre",     "₹45-60K",       WaterLevel.MEDIUM,  75, "Popular summer fruit crop")
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun CropSuggestionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val engine  = remember { CropSuggestionEngine(context) }
    val scope   = rememberCoroutineScope()

    var location       by remember { mutableStateOf("Pune, MH") }
    var selectedSeason by remember { mutableStateOf<Season?>(null) }
    var landSize       by remember { mutableStateOf("") }

    // Soil / climate inputs with sensible defaults
    var nitrogen    by remember { mutableStateOf("90") }
    var phosphorus  by remember { mutableStateOf("42") }
    var potassium   by remember { mutableStateOf("43") }
    var temperature by remember { mutableStateOf("25") }
    var humidity    by remember { mutableStateOf("71") }
    var ph          by remember { mutableStateOf("6.5") }
    var rainfall    by remember { mutableStateOf("100") }

    var predictedCrop by remember { mutableStateOf<String?>(null) }
    var isLoading     by remember { mutableStateOf(false) }

    fun runSuggestion() {
        scope.launch {
            isLoading = true
            val result = withContext(Dispatchers.Default) {
                try {
                    engine.suggest(
                        n        = nitrogen.toFloatOrNull()    ?: 90f,
                        p        = phosphorus.toFloatOrNull()  ?: 42f,
                        k        = potassium.toFloatOrNull()   ?: 43f,
                        temp     = temperature.toFloatOrNull() ?: 25f,
                        humidity = humidity.toFloatOrNull()    ?: 71f,
                        ph       = ph.toFloatOrNull()          ?: 6.5f,
                        rainfall = rainfall.toFloatOrNull()    ?: 100f
                    )
                } catch (e: Exception) { "rice" }
            }
            predictedCrop = result
            isLoading = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundLight),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item { KisanTopBar(title = "🌱 Smart Crop Suggestion", onBack = onBack) }
        item { Spacer(modifier = Modifier.height(16.dp)) }

        // ── Farm details card ─────────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SectionHeader(title = "Farm Details", emoji = "📝")
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("📍 Location", style = MaterialTheme.typography.labelLarge, color = PrimaryGreenDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = location, onValueChange = { location = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen, unfocusedBorderColor = SecondaryGreen),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("🗓 Season", style = MaterialTheme.typography.labelLarge, color = PrimaryGreenDark)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Season.entries.forEach { season ->
                            val isSelected = selectedSeason == season
                            Surface(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { selectedSeason = season },
                                color = if (isSelected) PrimaryGreen else Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = if (!isSelected) BorderStroke(1.dp, SecondaryGreen) else null
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(season.displayName, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else PrimaryGreenDark, fontSize = 14.sp)
                                    Text(season.displayNameHindi, fontSize = 12.sp, color = if (isSelected) Color.White.copy(alpha = 0.8f) else TextSecondary)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("📐 Land Size (acres)", style = MaterialTheme.typography.labelLarge, color = PrimaryGreenDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = landSize, onValueChange = { landSize = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g., 2.5") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen, unfocusedBorderColor = SecondaryGreen),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // ── Soil & climate inputs card ────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SectionHeader(title = "Soil & Climate", emoji = "🧪")
                    Text("Adjust values or use defaults for your region", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SoilInput("N (kg/ha)", nitrogen,    { nitrogen = it },    Modifier.weight(1f))
                        SoilInput("P (kg/ha)", phosphorus,  { phosphorus = it },  Modifier.weight(1f))
                        SoilInput("K (kg/ha)", potassium,   { potassium = it },   Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SoilInput("Temp (°C)", temperature, { temperature = it }, Modifier.weight(1f))
                        SoilInput("Humidity%", humidity,    { humidity = it },    Modifier.weight(1f))
                        SoilInput("pH",        ph,          { ph = it },          Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SoilInput("Rainfall (mm/yr)", rainfall, { rainfall = it }, Modifier.fillMaxWidth())
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }

        // ── Submit button ─────────────────────────────────────────────────
        item {
            Button(
                onClick = { runSuggestion() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("🔍 Get AI Crop Suggestion", style = MaterialTheme.typography.labelLarge, color = Color.White, fontSize = 18.sp)
                }
            }
        }

        // ── Result ────────────────────────────────────────────────────────
        if (predictedCrop != null) {
            item { Spacer(modifier = Modifier.height(24.dp)) }
            item {
                val crop    = predictedCrop!!
                val details = CROP_DB[crop]
                if (details != null) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader(title = "AI Recommendation", emoji = "🤖")
                        Spacer(modifier = Modifier.height(12.dp))
                        CropResultCard(
                            cropName       = crop.replaceFirstChar { it.uppercaseChar() },
                            nameHindi      = details.nameHindi,
                            emoji          = details.emoji,
                            season         = details.season.displayName,
                            yieldPerAcre   = details.yieldPerAcre,
                            profitEstimate = details.profitEstimate,
                            waterLevel     = details.water.displayName,
                            growingDays    = details.growingDays,
                            description    = details.description
                        )
                    }
                }
            }
        }
    }
}

// ── Soil input field ──────────────────────────────────────────────────────────

@Composable
private fun SoilInput(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen, unfocusedBorderColor = SecondaryGreen),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

// ── Result card ───────────────────────────────────────────────────────────────

@Composable
private fun CropResultCard(
    cropName: String, nameHindi: String, emoji: String, season: String,
    yieldPerAcre: String, profitEstimate: String, waterLevel: String,
    growingDays: Int, description: String
) {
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
                    Text(emoji, fontSize = 36.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(cropName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
                        Text(nameHindi, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                StatusChip(text = "Best Match", color = RiskLow)
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SecondaryGreenLight, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow(label = "📊 Expected Yield",    value = yieldPerAcre)
            InfoRow(label = "💰 Profit Estimate",   value = profitEstimate, valueColor = SuccessGreen)
            InfoRow(label = "💧 Water Requirement", value = waterLevel)
            InfoRow(label = "⏱ Growing Days",      value = "$growingDays days")
            InfoRow(label = "🌿 Season",            value = season)
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
