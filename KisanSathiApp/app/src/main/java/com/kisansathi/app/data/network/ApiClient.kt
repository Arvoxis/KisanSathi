package com.kisansathi.app.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Emulator → 10.0.2.2  |  Physical device → replace with your laptop's WiFi IP e.g. 192.168.1.5
    const val BASE_URL = "http://10.98.164.74:8000/"

    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
