package com.kisansathi.app.data.repository

import com.kisansathi.app.data.local.KisanSathiDatabase
import com.kisansathi.app.data.local.entity.*
import com.kisansathi.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CropRepository(private val database: KisanSathiDatabase) {

    fun getAllCrops(): Flow<List<Crop>> = database.cropDao().getAllCrops().map { entities ->
        entities.map { it.toDomain() }
    }

    fun getCropsBySeason(season: Season): Flow<List<Crop>> =
        database.cropDao().getCropsBySeason(season.name).map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun getCropById(id: Int): Crop? = database.cropDao().getCropById(id)?.toDomain()
}

class WeatherRepository(private val database: KisanSathiDatabase) {

    fun getWeatherForecast(): Flow<List<WeatherDay>> =
        database.weatherDao().getWeatherForecast().map { entities ->
            entities.map { it.toDomain() }
        }

    fun getAlerts(): Flow<List<WeatherAlert>> =
        database.weatherDao().getAlerts().map { entities ->
            entities.map { it.toDomain() }
        }
}

class MarketRepository(private val database: KisanSathiDatabase) {

    fun getAllPrices(): Flow<List<MarketPrice>> =
        database.marketDao().getAllPrices().map { entities ->
            entities.map { it.toDomain() }
        }

    fun searchPrices(query: String): Flow<List<MarketPrice>> =
        database.marketDao().searchPrices(query).map { entities ->
            entities.map { it.toDomain() }
        }
}

class SchemeRepository(private val database: KisanSathiDatabase) {

    fun getAllSchemes(): Flow<List<GovtScheme>> =
        database.schemeDao().getAllSchemes().map { entities ->
            entities.map { it.toDomain() }
        }

    fun searchSchemes(query: String): Flow<List<GovtScheme>> =
        database.schemeDao().searchSchemes(query).map { entities ->
            entities.map { it.toDomain() }
        }
}

class ChatRepository(private val database: KisanSathiDatabase) {

    fun getAllMessages(): Flow<List<ChatMessage>> =
        database.chatDao().getAllMessages().map { entities ->
            entities.map { ChatMessage(it.id, it.text, it.isUser, it.timestamp) }
        }

    suspend fun insertMessage(message: ChatMessage) {
        database.chatDao().insert(
            ChatMessageEntity(message.id, message.text, message.isUser, message.timestamp)
        )
    }

    suspend fun clearHistory() {
        database.chatDao().deleteAll()
    }
}

// Extension functions to map entities to domain models
private fun CropEntity.toDomain() = Crop(
    id = id,
    name = name,
    nameHindi = nameHindi,
    season = Season.valueOf(season),
    expectedYieldPerAcre = expectedYieldPerAcre,
    profitEstimate = profitEstimate,
    waterRequirement = WaterLevel.valueOf(waterRequirement),
    riskLevel = RiskLevel.valueOf(riskLevel),
    costPerAcre = costPerAcre,
    sellingPricePerQuintal = sellingPricePerQuintal,
    growingDays = growingDays,
    description = description,
    descriptionHindi = descriptionHindi,
    iconEmoji = iconEmoji
)

private fun WeatherEntity.toDomain() = WeatherDay(
    id = id,
    date = date,
    dayName = dayName,
    dayNameHindi = dayNameHindi,
    tempMax = tempMax,
    tempMin = tempMin,
    condition = WeatherCondition.valueOf(condition),
    humidity = humidity,
    rainChance = rainChance,
    windSpeed = windSpeed
)

private fun WeatherAlertEntity.toDomain() = WeatherAlert(
    id = id,
    type = AlertType.valueOf(type),
    title = title,
    titleHindi = titleHindi,
    message = message,
    messageHindi = messageHindi,
    severity = RiskLevel.valueOf(severity)
)

private fun MarketPriceEntity.toDomain() = MarketPrice(
    id = id,
    cropName = cropName,
    cropNameHindi = cropNameHindi,
    todayPrice = todayPrice,
    lastWeekPrice = lastWeekPrice,
    unit = unit,
    market = market,
    marketHindi = marketHindi,
    trend = PriceTrend.valueOf(trend),
    iconEmoji = iconEmoji
)

private fun GovtSchemeEntity.toDomain() = GovtScheme(
    id = id,
    name = name,
    nameHindi = nameHindi,
    description = description,
    descriptionHindi = descriptionHindi,
    benefits = benefits,
    benefitsHindi = benefitsHindi,
    eligibility = eligibility,
    eligibilityHindi = eligibilityHindi,
    state = state,
    stateHindi = stateHindi,
    cropType = cropType,
    cropTypeHindi = cropTypeHindi,
    iconEmoji = iconEmoji
)
