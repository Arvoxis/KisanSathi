package com.kisansathi.app.domain.model

data class Crop(
    val id: Int,
    val name: String,
    val nameHindi: String,
    val season: Season,
    val expectedYieldPerAcre: String,
    val profitEstimate: String,
    val waterRequirement: WaterLevel,
    val riskLevel: RiskLevel,
    val costPerAcre: String,
    val sellingPricePerQuintal: String,
    val growingDays: Int,
    val description: String,
    val descriptionHindi: String,
    val iconEmoji: String
)

enum class Season(val displayName: String, val displayNameHindi: String) {
    KHARIF("Kharif", "खरीफ"),
    RABI("Rabi", "रबी"),
    ZAID("Zaid", "ज़ायद")
}

enum class WaterLevel(val displayName: String, val displayNameHindi: String) {
    LOW("Low", "कम"),
    MEDIUM("Medium", "मध्यम"),
    HIGH("High", "अधिक")
}

enum class RiskLevel(val displayName: String, val displayNameHindi: String) {
    LOW("Low Risk", "कम जोखिम"),
    MODERATE("Moderate Risk", "मध्यम जोखिम"),
    HIGH("High Risk", "अधिक जोखिम")
}

data class WeatherDay(
    val id: Int,
    val date: String,
    val dayName: String,
    val dayNameHindi: String,
    val tempMax: Int,
    val tempMin: Int,
    val condition: WeatherCondition,
    val humidity: Int,
    val rainChance: Int,
    val windSpeed: Int
)

enum class WeatherCondition(
    val displayName: String,
    val displayNameHindi: String,
    val emoji: String
) {
    SUNNY("Sunny", "धूप", "☀️"),
    PARTLY_CLOUDY("Partly Cloudy", "आंशिक बादल", "⛅"),
    CLOUDY("Cloudy", "बादल", "☁️"),
    RAINY("Rainy", "बारिश", "\uD83C\uDF27️"),
    STORMY("Stormy", "तूफ़ान", "⛈️"),
    HEATWAVE("Heatwave", "लू", "🌡️")
}

data class WeatherAlert(
    val id: Int,
    val type: AlertType,
    val title: String,
    val titleHindi: String,
    val message: String,
    val messageHindi: String,
    val severity: RiskLevel
)

enum class AlertType {
    RAIN, HEATWAVE, STORM, FROST, FLOOD
}

data class MarketPrice(
    val id: Int,
    val cropName: String,
    val cropNameHindi: String,
    val todayPrice: Double,
    val lastWeekPrice: Double,
    val unit: String,
    val market: String,
    val marketHindi: String,
    val trend: PriceTrend,
    val iconEmoji: String
)

enum class PriceTrend {
    UP, DOWN, STABLE
}

data class GovtScheme(
    val id: Int,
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

data class CropRisk(
    val overallScore: Int,
    val weatherRisk: Int,
    val marketRisk: Int,
    val pestRisk: Int,
    val soilRisk: Int,
    val cropName: String,
    val cropNameHindi: String
)

data class PlantDiagnosis(
    val diseaseName: String,
    val diseaseNameHindi: String,
    val confidence: Float,
    val remedy: String,
    val remedyHindi: String,
    val dosage: String,
    val dosageHindi: String,
    val severity: RiskLevel
)

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
