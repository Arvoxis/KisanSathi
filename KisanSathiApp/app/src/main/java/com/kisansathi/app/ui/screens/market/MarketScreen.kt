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
import com.kisansathi.app.data.repository.MarketRepository
import com.kisansathi.app.domain.model.MarketPrice
import com.kisansathi.app.domain.model.PriceTrend
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*

@Composable
fun MarketScreen(onBack: () -> Unit) {
    val repository = remember { MarketRepository(KisanSathiApp.instance.database) }
    var searchQuery by remember { mutableStateOf("") }

    val prices by (if (searchQuery.isBlank()) {
        repository.getAllPrices()
    } else {
        repository.searchPrices(searchQuery)
    }).collectAsState(initial = emptyList())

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

            // Market summary
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MarketSummaryItem(
                            label = "Crops",
                            value = "${prices.size}",
                            emoji = "🌾"
                        )
                        MarketSummaryItem(
                            label = "Trending Up",
                            value = "${prices.count { it.trend == PriceTrend.UP }}",
                            emoji = "📈"
                        )
                        MarketSummaryItem(
                            label = "Trending Down",
                            value = "${prices.count { it.trend == PriceTrend.DOWN }}",
                            emoji = "📉"
                        )
                    }
                }
            }

            item {
                SectionHeader(title = "Today's Prices", emoji = "💰")
            }

            // Price list
            items(prices) { price ->
                MarketPriceCard(price = price)
            }
        }
    }
}

@Composable
private fun MarketSummaryItem(label: String, value: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun MarketPriceCard(price: MarketPrice) {
    val trendColor = when (price.trend) {
        PriceTrend.UP -> TrendUp
        PriceTrend.DOWN -> TrendDown
        PriceTrend.STABLE -> TrendNeutral
    }
    val trendArrow = when (price.trend) {
        PriceTrend.UP -> "↑"
        PriceTrend.DOWN -> "↓"
        PriceTrend.STABLE -> "→"
    }
    val changePercent = if (price.lastWeekPrice > 0) {
        ((price.todayPrice - price.lastWeekPrice) / price.lastWeekPrice * 100)
    } else 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Crop icon
            Text(price.iconEmoji, fontSize = 36.sp)

            Spacer(modifier = Modifier.width(16.dp))

            // Crop info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = price.cropName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreenDark
                )
                Text(
                    text = price.cropNameHindi,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = price.market,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            // Price info
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${String.format("%.0f", price.todayPrice)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreenDark
                )
                Text(
                    text = price.unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusChip(
                    text = "$trendArrow ${String.format("%.1f", kotlin.math.abs(changePercent))}%",
                    color = trendColor
                )
            }
        }
    }
}
