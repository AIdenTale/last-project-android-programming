package com.example.lab_9.network

import android.content.Context
import com.example.lab_9.utils.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    
    // Для эмулятора используйте 10.0.2.2
    // Для реального устройства используйте IP компьютера в локальной сети
    private const val BASE_URL = "http://10.0.2.2:8091/"
    
    private var tokenManager: TokenManager? = null
    
    fun initialize(context: Context) {
        tokenManager = TokenManager(context)
    }
    
    private val authInterceptor = Interceptor { chain ->
        val token = tokenManager?.getToken()
        val request = chain.request().newBuilder()
        
        if (!token.isNullOrEmpty()) {
            request.addHeader("Authorization", "Bearer $token")
        }
        
        chain.proceed(request.build())
    }
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    val api: HabitTrackerApi by lazy {
        retrofit.create(HabitTrackerApi::class.java)
    }
}

