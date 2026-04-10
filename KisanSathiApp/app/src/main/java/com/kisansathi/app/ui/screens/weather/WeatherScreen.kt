package com.kisansathi.app.ui.screens.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.kisansathi.app.data.repository.WeatherRepository
import com.kisansathi.app.domain.model.*
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*

@Composable
fun WeatherScreen(onBack: () -> Unit) {
    val repository = remember { WeatherRepository(KisanSathiApp.instance.database) }
    val forecast by repository.getWeatherForecast().collectAsState(initial = emptyList())
    val alerts by repository.getAlerts().collectAsState(initial = emptyList())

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
            // Today's weather hero
            if (forecast.isNotEmpty()) {
                item {
                    TodayWeatherCard(weather = forecast.first())
                }
            }

            // Alerts
            if (alerts.isNotEmpty()) {
                item {
                    SectionHeader(title = "Active Alerts", emoji = "🚨")
                }
                items(alerts) { alert ->
                    val emoji = when (alert.type) {
                        AlertType.RAIN -> "🌧"
                        AlertType.HEATWAVE -> "🌡"
                        AlertType.STORM -> "⛈"
                        AlertType.FROST -> "❄️"
                        AlertType.FLOOD -> "🌊"
                    }
                    WeatherAlertBanner(
                        emoji = emoji,
                        title = alert.title,
                        message = alert.message,
                        severity = alert.severity.name
                    )
                }
            }

            // 7-day forecast
            item {
                SectionHeader(title = "7-Day Forecast", emoji = "📅")
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(forecast) { day ->
                        ForecastDayCard(weather = day)
                    }
                }
            }

            // Detailed forecast list
            item {
                SectionHeader(title = "Detailed Forecast", emoji = "📋")
            }

            items(forecast) { day ->
                DetailedForecastRow(weather = day)
            }
        }
    }
}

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
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${weather.tempMax}°C",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = weather.condition.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Text(
                        text = weather.condition.emoji,
                        fontSize = 64.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WeatherStatItem("💧", "Humidity", "${weather.humidity}%")
                    WeatherStatItem("🌧", "Rain", "${weather.rainChance}%")
                    WeatherStatItem("💨", "Wind", "${weather.windSpeed} km/h")
                    WeatherStatItem("🌡", "Min", "${weather.tempMin}°C")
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
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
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

@Composable
private fun ForecastDayCard(weather: WeatherDay) {
    Card(
        modifier = Modifier.width(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = weather.dayName.take(3),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(weather.condition.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${weather.tempMax}°",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreenDark
            )
            Text(
                text = "${weather.tempMin}°",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (weather.rainChance > 30) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "💧${weather.rainChance}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = RainyBlue
                )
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(weather.condition.emoji, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = weather.dayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryGreenDark
                    )
                    Text(
                        text = weather.condition.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${weather.tempMax}° / ${weather.tempMin}°",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundLight
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💧", fontSize = 12.sp)
                    Text(
                        text = " ${weather.rainChance}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (weather.rainChance > 50) RainyBlue else TextSecondary
                    )
                }
            }
        }
    }
}
