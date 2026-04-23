package com.kisansathi.app.data.network

data class WeatherForecastItem(
    val datetime: String,
    val temp_c: Double,
    val humidity: Int,
    val description: String,
    val rain_mm: Double,
    val wind_kmh: Double
)

data class WeatherApiResponse(
    val city: String,
    val forecast: List<WeatherForecastItem>,
    val alerts: List<String>
)

data class MarketPriceItem(
    val crop: String,
    val price_today: Double,
    val price_last_week: Double,
    val trend: String,
    val unit: String,
    val advice: String
)

data class MarketApiResponse(
    val district: String,
    val prices: List<MarketPriceItem>
)

data class RiskScoreRequest(
    val crop: String,
    val district: String,
    val season: String
)

data class RiskBreakdownApi(
    val weather_risk: Int,
    val market_risk: Int,
    val pest_risk: Int,
    val soil_risk: Int
)

data class RiskScoreApiResponse(
    val overall_score: Int,
    val color_band: String,
    val band_label: String,
    val explanation: String,
    val breakdown: RiskBreakdownApi
)
