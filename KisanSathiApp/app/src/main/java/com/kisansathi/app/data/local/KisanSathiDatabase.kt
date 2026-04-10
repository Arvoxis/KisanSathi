package com.kisansathi.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kisansathi.app.data.local.dao.*
import com.kisansathi.app.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CropEntity::class,
        WeatherEntity::class,
        WeatherAlertEntity::class,
        MarketPriceEntity::class,
        GovtSchemeEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KisanSathiDatabase : RoomDatabase() {

    abstract fun cropDao(): CropDao
    abstract fun weatherDao(): WeatherDao
    abstract fun marketDao(): MarketDao
    abstract fun schemeDao(): SchemeDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: KisanSathiDatabase? = null

        fun getInstance(context: Context): KisanSathiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KisanSathiDatabase::class.java,
                    "kisansathi_database"
                )
                    .addCallback(SeedDatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedDatabase(database)
                }
            }
        }
    }
}

private suspend fun seedDatabase(database: KisanSathiDatabase) {
    // Seed Crops
    database.cropDao().insertAll(
        listOf(
            CropEntity(1, "Rice", "धान", "KHARIF", "25-30 quintals", "₹45,000-60,000", "HIGH", "LOW", "₹25,000", "₹2,183", 120, "Staple food crop, best in monsoon season", "मुख्य खाद्य फसल, मानसून के मौसम में सर्वोत्तम", "🌾"),
            CropEntity(2, "Wheat", "गेहूं", "RABI", "20-25 quintals", "₹40,000-55,000", "MEDIUM", "LOW", "₹20,000", "₹2,275", 140, "Winter crop, needs cool weather for germination", "सर्दियों की फसल, अंकुरण के लिए ठंडा मौसम चाहिए", "🌾"),
            CropEntity(3, "Cotton", "कपास", "KHARIF", "8-12 quintals", "₹50,000-70,000", "MEDIUM", "MODERATE", "₹30,000", "₹6,620", 180, "Cash crop with good export demand", "नकदी फसल, निर्यात की अच्छी मांग", "🏵️"),
            CropEntity(4, "Sugarcane", "गन्ना", "KHARIF", "350-400 quintals", "₹80,000-1,20,000", "HIGH", "LOW", "₹40,000", "₹315", 360, "Long duration crop with assured market", "लंबी अवधि की फसल, बाज़ार की गारंटी", "🎋"),
            CropEntity(5, "Mustard", "सरसों", "RABI", "8-12 quintals", "₹35,000-50,000", "LOW", "LOW", "₹15,000", "₹5,650", 120, "Oil seed crop, low water needs", "तिलहन फसल, कम पानी की आवश्यकता", "🌻"),
            CropEntity(6, "Maize", "मक्का", "KHARIF", "30-40 quintals", "₹35,000-45,000", "MEDIUM", "MODERATE", "₹18,000", "₹2,090", 100, "Versatile crop for food and feed", "भोजन और चारे के लिए बहुमुखी फसल", "🌽"),
            CropEntity(7, "Soybean", "सोयाबीन", "KHARIF", "10-15 quintals", "₹40,000-55,000", "MEDIUM", "MODERATE", "₹20,000", "₹4,600", 100, "High protein crop with growing demand", "उच्च प्रोटीन फसल, बढ़ती मांग", "🫘"),
            CropEntity(8, "Tomato", "टमाटर", "ZAID", "200-300 quintals", "₹60,000-1,00,000", "HIGH", "HIGH", "₹35,000", "₹1,500", 75, "High value vegetable crop", "उच्च मूल्य वाली सब्जी फसल", "🍅"),
            CropEntity(9, "Potato", "आलू", "RABI", "150-200 quintals", "₹50,000-80,000", "MEDIUM", "MODERATE", "₹25,000", "₹1,200", 90, "Popular vegetable crop with steady demand", "लोकप्रिय सब्जी फसल, स्थिर मांग", "🥔"),
            CropEntity(10, "Onion", "प्याज़", "RABI", "100-150 quintals", "₹55,000-90,000", "LOW", "HIGH", "₹22,000", "₹2,000", 120, "Price volatile but high demand crop", "कीमत में उतार-चढ़ाव लेकिन उच्च मांग", "🧅")
        )
    )

    // Seed Weather
    database.weatherDao().insertWeather(
        listOf(
            WeatherEntity(1, "2026-04-10", "Thursday", "गुरुवार", 38, 24, "SUNNY", 45, 10, 12),
            WeatherEntity(2, "2026-04-11", "Friday", "शुक्रवार", 39, 25, "SUNNY", 42, 5, 10),
            WeatherEntity(3, "2026-04-12", "Saturday", "शनिवार", 37, 26, "PARTLY_CLOUDY", 55, 30, 15),
            WeatherEntity(4, "2026-04-13", "Sunday", "रविवार", 34, 24, "RAINY", 75, 80, 20),
            WeatherEntity(5, "2026-04-14", "Monday", "सोमवार", 33, 23, "RAINY", 80, 90, 25),
            WeatherEntity(6, "2026-04-15", "Tuesday", "मंगलवार", 35, 24, "CLOUDY", 60, 40, 14),
            WeatherEntity(7, "2026-04-16", "Wednesday", "बुधवार", 37, 25, "SUNNY", 48, 15, 11)
        )
    )

    // Seed Weather Alerts
    database.weatherDao().insertAlerts(
        listOf(
            WeatherAlertEntity(1, "RAIN", "Heavy Rain Expected", "भारी बारिश की संभावना", "Heavy rainfall expected on Sunday-Monday. Protect harvested crops.", "रविवार-सोमवार को भारी बारिश की संभावना। कटी हुई फसल को सुरक्षित करें।", "MODERATE"),
            WeatherAlertEntity(2, "HEATWAVE", "Heatwave Warning", "लू की चेतावनी", "Temperature may exceed 40°C on Friday. Ensure irrigation and shade for crops.", "शुक्रवार को तापमान 40°C से अधिक हो सकता है। फसलों की सिंचाई और छाया सुनिश्चित करें।", "HIGH")
        )
    )

    // Seed Market Prices
    database.marketDao().insertAll(
        listOf(
            MarketPriceEntity(1, "Rice", "धान", 2183.0, 2150.0, "₹/quintal", "Azadpur Mandi", "आज़ादपुर मंडी", "UP", "🌾"),
            MarketPriceEntity(2, "Wheat", "गेहूं", 2275.0, 2300.0, "₹/quintal", "Azadpur Mandi", "आज़ादपुर मंडी", "DOWN", "🌾"),
            MarketPriceEntity(3, "Cotton", "कपास", 6620.0, 6400.0, "₹/quintal", "Rajkot Market", "राजकोट मार्केट", "UP", "🏵️"),
            MarketPriceEntity(4, "Tomato", "टमाटर", 1500.0, 1800.0, "₹/quintal", "Azadpur Mandi", "आज़ादपुर मंडी", "DOWN", "🍅"),
            MarketPriceEntity(5, "Onion", "प्याज़", 2000.0, 1900.0, "₹/quintal", "Nashik Market", "नासिक मार्केट", "UP", "🧅"),
            MarketPriceEntity(6, "Potato", "आलू", 1200.0, 1250.0, "₹/quintal", "Agra Mandi", "आगरा मंडी", "DOWN", "🥔"),
            MarketPriceEntity(7, "Soybean", "सोयाबीन", 4600.0, 4500.0, "₹/quintal", "Indore Market", "इंदौर मार्केट", "UP", "🫘"),
            MarketPriceEntity(8, "Mustard", "सरसों", 5650.0, 5600.0, "₹/quintal", "Jaipur Mandi", "जयपुर मंडी", "UP", "🌻"),
            MarketPriceEntity(9, "Maize", "मक्का", 2090.0, 2100.0, "₹/quintal", "Davangere Market", "दावणगेरे मार्केट", "STABLE", "🌽"),
            MarketPriceEntity(10, "Sugarcane", "गन्ना", 315.0, 315.0, "₹/quintal", "Muzaffarnagar", "मुज़फ्फ़रनगर", "STABLE", "🎋")
        )
    )

    // Seed Govt Schemes
    database.schemeDao().insertAll(
        listOf(
            GovtSchemeEntity(1, "PM-KISAN", "पीएम-किसान", "Direct income support of ₹6,000/year to farmer families", "किसान परिवारों को ₹6,000/वर्ष की प्रत्यक्ष आय सहायता", "₹6,000 per year in 3 installments", "3 किस्तों में ₹6,000 प्रति वर्ष", "All farmer families with cultivable land", "खेती योग्य भूमि वाले सभी किसान परिवार", "All", "सभी", "All Crops", "सभी फसलें", "💰"),
            GovtSchemeEntity(2, "PM Fasal Bima Yojana", "पीएम फसल बीमा योजना", "Crop insurance scheme against crop loss", "फसल हानि के खिलाफ फसल बीमा योजना", "Insurance cover for crop loss due to natural calamities", "प्राकृतिक आपदाओं से फसल हानि के लिए बीमा कवर", "All farmers growing notified crops", "अधिसूचित फसलें उगाने वाले सभी किसान", "All", "सभी", "All Crops", "सभी फसलें", "🛡️"),
            GovtSchemeEntity(3, "Soil Health Card", "मृदा स्वास्थ्य कार्ड", "Soil testing and health card for nutrient management", "पोषक तत्व प्रबंधन के लिए मिट्टी परीक्षण और स्वास्थ्य कार्ड", "Free soil testing and fertilizer recommendations", "मुफ्त मिट्टी परीक्षण और उर्वरक सिफारिशें", "All farmers", "सभी किसान", "All", "सभी", "All Crops", "सभी फसलें", "🧪"),
            GovtSchemeEntity(4, "Kisan Credit Card", "किसान क्रेडिट कार्ड", "Credit facility for agricultural needs", "कृषि आवश्यकताओं के लिए ऋण सुविधा", "Credit up to ₹3 lakh at 4% interest", "4% ब्याज पर ₹3 लाख तक ऋण", "All farmers, sharecroppers, tenant farmers", "सभी किसान, बटाईदार, किरायेदार किसान", "All", "सभी", "All Crops", "सभी फसलें", "💳"),
            GovtSchemeEntity(5, "E-NAM (National Agriculture Market)", "ई-नाम (राष्ट्रीय कृषि बाज़ार)", "Online trading platform for agricultural commodities", "कृषि उत्पादों के लिए ऑनलाइन ट्रेडिंग प्लेटफ़ॉर्म", "Better prices through competitive online bidding", "प्रतिस्पर्धी ऑनलाइन बोली के माध्यम से बेहतर कीमत", "Farmers with produce to sell", "बेचने के लिए उत्पाद वाले किसान", "All", "सभी", "All Crops", "सभी फसलें", "📱"),
            GovtSchemeEntity(6, "PM Krishi Sinchai Yojana", "पीएम कृषि सिंचाई योजना", "Micro irrigation and water management support", "सूक्ष्म सिंचाई और जल प्रबंधन सहायता", "Subsidy on drip and sprinkler irrigation systems", "ड्रिप और स्प्रिंकलर सिंचाई प्रणालियों पर सब्सिडी", "All farmers with own/leased land", "स्वयं/पट्टे पर भूमि वाले सभी किसान", "All", "सभी", "All Crops", "सभी फसलें", "💧")
        )
    )
}
