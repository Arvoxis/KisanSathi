package com.kisansathi.app.ui.screens.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.KisanSathiApp
import com.kisansathi.app.data.network.ApiClient
import com.kisansathi.app.data.network.MarketPriceItem
import com.kisansathi.app.data.repository.MarketRepository
import com.kisansathi.app.domain.model.MarketPrice
import com.kisansathi.app.domain.model.PriceTrend
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*
import kotlinx.coroutines.launch

private val DISTRICTS = listOf("Pune", "Nagpur", "Wardha")

// Lookup: crop name → (Hindi name, emoji)
private val CROP_META = mapOf(
    "Soybean" to Pair("सोयाबीन", "🫘"),
    "Cotton"  to Pair("कपास",    "🌸"),
    "Wheat"   to Pair("गेहूं",   "🌾"),
    "Maize"   to Pair("मक्का",  "🌽"),
    "Rice"    to Pair("धान",    "🍚"),
    "Orange"  to Pair("संतरा",   "🍊"),
    "Jowar"   to Pair("ज्वार",  "🌾")
)

@Composable
fun MarketScreen(onBack: () -> Unit) {
    val repository = remember { MarketRepository(KisanSathiApp.instance.database) }
    val dbPrices by repository.getAllPrices().collectAsState(initial = emptyList())

    var selectedDistrict by remember { mutableStateOf("Pune") }
    var apiPrices  by remember { mutableStateOf<List<MarketPrice>?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading   by remember { mutableStateOf(false) }
    var errorMsg    by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    // Prefer live API data, fall back to seeded DB
    val allPrices = apiPrices ?: dbPrices
    val prices = if (searchQuery.isBlank()) allPrices
                 else allPrices.filter { it.cropName.contains(searchQuery, ignoreCase = true) }

    fun fetchMarket(district: String) {
        scope.launch {
            isLoading = true
            errorMsg  = null
            try {
                val resp = ApiClient.service.getMarket(district.lowercase())
                apiPrices = resp.prices.mapIndexed { i, item -> item.toMarketPrice(i, district) }
            } catch (e: Exception) {
                errorMsg = "Live prices unavailable — showing cached data"
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { fetchMarket(selectedDistrict) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        KisanTopBar(title = "📈 Market Trends", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // District selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DISTRICTS.forEach { district ->
                        FilterChip(
                            selected = selectedDistrict == district,
                            onClick = {
                                selectedDistrict = district
                                fetchMarket(district)
                            },
                            label = { Text(district, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("🔍 Search crops...") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = SecondaryGreen,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    singleLine = true
                )
            }

            // Error banner
            if (errorMsg != null) {
                item {
                    Text(
                        text = "⚠️ $errorMsg",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFF9C4), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    )
                }
            }

            // Loading
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryGreen, modifier = Modifier.size(32.dp))
                    }
                }
            }

            // Summary card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MarketSummaryItem("🌾", "Crops",        "${prices.size}")
                        MarketSummaryItem("📈", "Trending Up",  "${prices.count { it.trend == PriceTrend.UP }}")
                        MarketSummaryItem("📉", "Trending Down","${prices.count { it.trend == PriceTrend.DOWN }}")
                    }
                }
            }

            item { SectionHeader(title = "Today's Prices", emoji = "💰") }
            items(prices) { price -> MarketPriceCard(price = price) }
        }
    }
}

// ── Mapping helper ────────────────────────────────────────────────────────────

private fun MarketPriceItem.toMarketPrice(id: Int, district: String): MarketPrice {
    val meta   = CROP_META[crop] ?: Pair(crop, "🌾")
    val pTrend = when (trend.lowercase()) {
        "up"   -> PriceTrend.UP
        "down" -> PriceTrend.DOWN
        else   -> PriceTrend.STABLE
    }
    val districtCap = district.replaceFirstChar { it.uppercaseChar() }
    return MarketPrice(
        id              = id,
        cropName        = crop,
        cropNameHindi   = meta.first,
        todayPrice      = price_today,
        lastWeekPrice   = price_last_week,
        unit            = unit,
        market          = "$districtCap Mandi",
        marketHindi     = "$districtCap मंडी",
        trend           = pTrend,
        iconEmoji       = meta.second
    )
}

// ── UI components ─────────────────────────────────────────────────────────────

@Composable
private fun MarketSummaryItem(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
    }
}

@Composable
private fun MarketPriceCard(price: MarketPrice) {
    val trendColor = when (price.trend) {
        PriceTrend.UP     -> TrendUp
        PriceTrend.DOWN   -> TrendDown
        PriceTrend.STABLE -> TrendNeutral
    }
    val trendArrow = when (price.trend) {
        PriceTrend.UP     -> "↑"
        PriceTrend.DOWN   -> "↓"
        PriceTrend.STABLE -> "→"
    }
    val changePercent = if (price.lastWeekPrice > 0)
        ((price.todayPrice - price.lastWeekPrice) / price.lastWeekPrice * 100) else 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(price.iconEmoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(price.cropName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
                Text(price.cropNameHindi, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(price.market, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${String.format("%.0f", price.todayPrice)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
                Text(price.unit, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                StatusChip(
                    text = "$trendArrow ${String.format("%.1f", kotlin.math.abs(changePercent))}%",
                    color = trendColor
                )
            }
        }
    }
}
