package com.kisansathi.app.data.local.dao

import androidx.room.*
import com.kisansathi.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CropDao {
    @Query("SELECT * FROM crops")
    fun getAllCrops(): Flow<List<CropEntity>>

    @Query("SELECT * FROM crops WHERE season = :season")
    fun getCropsBySeason(season: String): Flow<List<CropEntity>>

    @Query("SELECT * FROM crops WHERE id = :id")
    suspend fun getCropById(id: Int): CropEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(crops: List<CropEntity>)

    @Query("DELETE FROM crops")
    suspend fun deleteAll()
}

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather ORDER BY id ASC")
    fun getWeatherForecast(): Flow<List<WeatherEntity>>

    @Query("SELECT * FROM weather_alerts")
    fun getAlerts(): Flow<List<WeatherAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: List<WeatherEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<WeatherAlertEntity>)

    @Query("DELETE FROM weather")
    suspend fun deleteAllWeather()

    @Query("DELETE FROM weather_alerts")
    suspend fun deleteAllAlerts()
}

@Dao
interface MarketDao {
    @Query("SELECT * FROM market_prices")
    fun getAllPrices(): Flow<List<MarketPriceEntity>>

    @Query("SELECT * FROM market_prices WHERE cropName LIKE '%' || :query || '%' OR cropNameHindi LIKE '%' || :query || '%'")
    fun searchPrices(query: String): Flow<List<MarketPriceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(prices: List<MarketPriceEntity>)

    @Query("DELETE FROM market_prices")
    suspend fun deleteAll()
}

@Dao
interface SchemeDao {
    @Query("SELECT * FROM govt_schemes")
    fun getAllSchemes(): Flow<List<GovtSchemeEntity>>

    @Query("SELECT * FROM govt_schemes WHERE state = :state OR state = 'All'")
    fun getSchemesByState(state: String): Flow<List<GovtSchemeEntity>>

    @Query("SELECT * FROM govt_schemes WHERE name LIKE '%' || :query || '%' OR nameHindi LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchSchemes(query: String): Flow<List<GovtSchemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schemes: List<GovtSchemeEntity>)

    @Query("DELETE FROM govt_schemes")
    suspend fun deleteAll()
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAll()
}
