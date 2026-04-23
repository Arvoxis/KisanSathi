package com.kisansathi.app.data.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @GET("weather/{city}")
    suspend fun getWeather(@Path("city") city: String): WeatherApiResponse

    @GET("market/{district}")
    suspend fun getMarket(@Path("district") district: String): MarketApiResponse

    @POST("risk-score")
    suspend fun getRiskScore(@Body request: RiskScoreRequest): RiskScoreApiResponse
}
