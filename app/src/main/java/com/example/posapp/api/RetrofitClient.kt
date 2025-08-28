package com.example.posapp.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Base URL for Android emulator -> XAMPP localhost
    // If using real device in same network, replace with PC's LAN IP e.g., http://192.168.0.100/pos_api/
    private const val BASE_URL = "http://10.0.2.2/pos_api/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ApiService::class.java)
    }
}
