package com.example.exam26a.di

import android.content.Context
import androidx.room.Room
import com.example.exam26a.data.*
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val rentalRepository: RentalRepository
    val webSocketManager: WebSocketManager
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val baseUrl = "http://127.0.0.1:2622/" // Updated for physical device + adb reverse

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(3, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "rental_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    override val rentalRepository: RentalRepository by lazy {
        RentalRepository(apiService, database.rentalDao())
    }

    override val webSocketManager: WebSocketManager by lazy {
        WebSocketManager(okHttpClient, gson)
    }
}
