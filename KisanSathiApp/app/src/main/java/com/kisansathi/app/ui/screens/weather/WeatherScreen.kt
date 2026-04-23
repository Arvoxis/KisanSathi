package com.kisansathi.app.ui.screens.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.kisansathi.app.KisanSathiApp
import com.kisansathi.app.data.network.ApiClient
import com.kisansathi.app.data.network.WeatherForecastItem
import com.kisansathi.app.data.repository.WeatherRepository
import com.kisansathi.app.domain.model.*
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*
import kotlinx.coroutines.launch

private val CITIES = listOf("Pune", "Nagpur", "Delhi", "Mumbai", "Lucknow", "Hyderabad", "Bangalore")

@Composable
fun WeatherScreen(onBack: () -> Unit) {
    val repository = remember { WeatherRepository(KisanSathiApp.instance.database) }
    val dbForecast by repository.getWeatherForecast().collectAsState(initial = emptyList())
    val dbAlerts   by repository.getAlerts().collectAsState(initial = emptyList())

    var selectedCity by remember { mutableStateOf("Pune") }
    var apiForecast  by remember { mutableStateOf<List<WeatherDay>?>(null) }
    var apiAlerts    by remember { mutableStateOf<List<WeatherAlert>?>(null) }
    var isLoading    by remember { mutableStateOf(false) }
    var errorMsg     by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    // Use live API data when available, fall back to seeded DB data
    val forecast = apiForecast ?: dbForecast
    val alerts   = apiAlerts   ?: dbAlerts

    fun fetchWeather(city: String) {
        scope.launch {
            isLoading = true
            errorMsg  = null
            try {
                val resp = ApiClient.service.getWeather(city)
                apiForecast = resp.forecast.mapIndexed { i, item -> item.toWeatherDay(i) }
                apiAlerts   = resp.alerts
                    .filter { !it.startsWith("No weather risks") }
                    .mapIndexed { i, msg -> msg.toWeatherAlert(i) }
            } catch (e: Exception) {
                errorMsg = "Live weather unavailable — showing cached data"
            }
            isLoading = false
        }
    }

    // Fetch on first load
    LaunchedEffect(Unit) { fetchWeather(selectedCity) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        KisanTopBar(title = "🌦 Weather Alerts", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // City selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CITIES.forEach { city ->
                        FilterChip(
                            selected = selectedCity == city,
                            onClick = {
                                selectedCity = city
                                fetchWeather(city)
                            },
                            label = { Text(city, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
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

            // Today's weather hero
            if (forecast.isNotEmpty()) {
                item { TodayWeatherCard(weather = forecast.first()) }
            }

            // Alerts
            if (alerts.isNotEmpty()) {
                item { SectionHeader(title = "Active Alerts", emoji = "🚨") }
                items(alerts) { alert ->
                    val emoji = when (alert.type) {
                        AlertType.RAIN     -> "🌧"
                        AlertType.HEATWAVE -> "🌡"
                        AlertType.STORM    -> "⛈"
                        AlertType.FROST    -> "❄️"
                        AlertType.FLOOD    -> "🌊"
                    }
                    WeatherAlertBanner(
                        emoji = emoji,
                        title = alert.title,
                        message = alert.message,
                        severity = alert.severity.name
                    )
                }
            }

            // Forecast
            item { SectionHeader(title = "Forecast", emoji = "📅") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(forecast) { day -> ForecastDayCard(weather = day) }
                }
            }
            item { SectionHeader(title = "Detailed Forecast", emoji = "📋") }
            items(forecast) { day -> DetailedForecastRow(weather = day) }
        }
    }
}

// ── Mapping helpers ──────────────────────────────────────────────────────────

private fun WeatherForecastItem.toWeatherDay(id: Int): WeatherDay {
    val parts    = datetime.split(" ")
    val timePart = parts.getOrNull(1)?.substring(0, 5) ?: ""
    val dayLabel = try {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val out = java.text.SimpleDateFormat("d MMM", java.util.Locale.getDefault())
        out.format(sdf.parse(parts[0])!!)
    } catch (e: Exception) { parts[0] }

    val condition = when {
        temp_c > 40                               -> WeatherCondition.HEATWAVE
        "thunderstorm" in description             -> WeatherCondition.STORMY
        "rain" in description || "drizzle" in description -> WeatherCondition.RAINY
        "overcast" in description                 -> WeatherCondition.CLOUDY
        "cloud" in description                    -> WeatherCondition.PARTLY_CLOUDY
        else                                      -> WeatherCondition.SUNNY
    }

    return WeatherDay(
        id         = id,
        date       = datetime,
        dayName    = "$dayLabel $timePart",
        dayNameHindi = "$dayLabel $timePart",
        tempMax    = temp_c.toInt(),
        tempMin    = (temp_c - 3).toInt(),
        condition  = condition,
        humidity   = humidity,
        rainChance = minOf(100, (rain_mm * 8).toInt()),
        windSpeed  = wind_kmh.toInt()
    )
}

private fun String.toWeatherAlert(id: Int): WeatherAlert {
    val lower = lowercase()
    val type = when {
        "rain"  in lower || "drizzle" in lower -> AlertType.RAIN
        "heat"  in lower                       -> AlertType.HEATWAVE
        "wind"  in lower                       -> AlertType.STORM
        "frost" in lower                       -> AlertType.FROST
        "flood" in lower                       -> AlertType.FLOOD
        else                                   -> AlertType.RAIN
    }
    val severity = when {
        "heavy" in lower || "extreme" in lower -> RiskLevel.HIGH
        else                                   -> RiskLevel.MODERATE
    }
    val titles = mapOf(
        AlertType.RAIN     to Pair("Rain Alert",     "बारिश चेतावनी"),
        AlertType.HEATWAVE to Pair("Heat Alert",     "गर्मी चेतावनी"),
        AlertType.STORM    to Pair("Wind Alert",     "हवा चेतावनी"),
        AlertType.FROST    to Pair("Frost Alert",    "पाला चेतावनी"),
        AlertType.FLOOD    to Pair("Flood Alert",    "बाढ़ चेतावनी")
    )
    val (title, titleHindi) = titles[type]!!
    return WeatherAlert(id, type, title, titleHindi, this, this, severity)
}

// ── UI Components (unchanged) ─────────────────────────────────────────────────

@Composable
private fun TodayWeatherCard(weather: WeatherDay) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = when (weather.condition) {
                            WeatherCondition.SUNNY, WeatherCondition.HEATWAVE ->
                                listOf(Color(0xFFFF9800), Color(0xFFFFC107))
                            WeatherCondition.RAINY, WeatherCondition.STORMY ->
                                listOf(Color(0xFF42A5F5), Color(0xFF1976D2))
                            else ->
                                listOf(PrimaryGreen, PrimaryGreenLight)
                        }
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text("Today", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${weather.tempMax}°C", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(weather.condition.displayName, style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.9f))
                    }
                    Text(weather.condition.emoji, fontSize = 64.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    WeatherStatItem("💧", "Humidity", "${weather.humidity}%")
                    WeatherStatItem("🌧", "Rain",     "${weather.rainChance}%")
                    WeatherStatItem("💨", "Wind",     "${weather.windSpeed} km/h")
                    WeatherStatItem("🌡", "Min",      "${weather.tempMin}°C")
                }
            }
        }
    }
}

@Composable
private fun WeatherStatItem(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
private fun ForecastDayCard(weather: WeatherDay) {
    Card(
        modifier = Modifier.width(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(weather.dayName.take(6), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(weather.condition.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("${weather.tempMax}°", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
            Text("${weather.tempMin}°", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            if (weather.rainChance > 30) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("💧${weather.rainChance}%", style = MaterialTheme.typography.labelSmall, color = RainyBlue)
            }
        }
    }
}

@Composable
private fun DetailedForecastRow(weather: WeatherDay) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(weather.condition.emoji, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(weather.dayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = PrimaryGreenDark)
                    Text(weather.condition.displayName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${weather.tempMax}° / ${weather.tempMin}°", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OnBackgroundLight)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💧", fontSize = 12.sp)
                    Text(" ${weather.rainChance}%", style = MaterialTheme.typography.labelSmall, color = if (weather.rainChance > 50) RainyBlue else TextSecondary)
                }
            }
        }
    }
}
