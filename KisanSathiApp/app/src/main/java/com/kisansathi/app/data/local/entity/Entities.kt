package com.kisansathi.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crops")
data class CropEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val nameHindi: String,
    val season: String,
    val expectedYieldPerAcre: String,
    val profitEstimate: String,
    val waterRequirement: String,
    val riskLevel: String,
    val costPerAcre: String,
    val sellingPricePerQuintal: String,
    val growingDays: Int,
    val description: String,
    val descriptionHindi: String,
    val iconEmoji: String
)

@Entity(tableName = "weather")
data class WeatherEntity(
    @PrimaryKey val id: Int,
    val date: String,
    val dayName: String,
    val dayNameHindi: String,
    val tempMax: Int,
    val tempMin: Int,
    val condition: String,
    val humidity: Int,
    val rainChance: Int,
    val windSpeed: Int
)

@Entity(tableName = "weather_alerts")
data class WeatherAlertEntity(
    @PrimaryKey val id: Int,
    val type: String,
    val title: String,
    val titleHindi: String,
    val message: String,
    val messageHindi: String,
    val severity: String
)

@Entity(tableName = "market_prices")
data class MarketPriceEntity(
    @PrimaryKey val id: Int,
    val cropName: String,
    val cropNameHindi: String,
    val todayPrice: Double,
    val lastWeekPrice: Double,
    val unit: String,
    val market: String,
    val marketHindi: String,
    val trend: String,
    val iconEmoji: String
)

@Entity(tableName = "govt_schemes")
data class GovtSchemeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val nameHindi: String,
    val description: String,
    val descriptionHindi: String,
    val benefits: String,
    val benefitsHindi: String,
    val eligibility: String,
    val eligibilityHindi: String,
    val state: String,
    val stateHindi: String,
    val cropType: String,
    val cropTypeHindi: String,
    val iconEmoji: String
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: Long,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long
)
