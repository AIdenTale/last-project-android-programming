package com.example.lab_9.network

import com.example.lab_9.models.*
import retrofit2.Response
import retrofit2.http.*

interface HabitTrackerApi {
    
    // Auth endpoints
    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    
    @GET("api/profile")
    suspend fun getProfile(): Response<User>
    
    // Habit endpoints
    @GET("api/habits")
    suspend fun getHabits(): Response<List<Habit>>
    
    @GET("api/habits/{id}")
    suspend fun getHabit(@Path("id") habitId: Int): Response<Habit>
    
    @POST("api/habits")
    suspend fun createHabit(@Body habit: CreateHabitRequest): Response<Habit>
    
    @PUT("api/habits/{id}")
    suspend fun updateHabit(
        @Path("id") habitId: Int,
        @Body habit: UpdateHabitRequest
    ): Response<Habit>
    
    @DELETE("api/habits/{id}")
    suspend fun deleteHabit(@Path("id") habitId: Int): Response<Unit>
    
    // Log endpoints
    @POST("api/habits/{id}/log")
    suspend fun logHabit(
        @Path("id") habitId: Int,
        @Body log: LogHabitRequest
    ): Response<HabitLog>
    
    @GET("api/habits/{id}/logs-only")
    suspend fun getHabitLogs(
        @Path("id") habitId: Int,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<List<HabitLog>>
    
    @DELETE("api/habits/{id}/logs/{logId}")
    suspend fun deleteLog(
        @Path("id") habitId: Int,
        @Path("logId") logId: Int
    ): Response<Unit>
    
    // Statistics
    @GET("api/habits/{id}/statistics")
    suspend fun getHabitStatistics(@Path("id") habitId: Int): Response<StatisticsResponse>
    
    @GET("api/statistics")
    suspend fun getAllStatistics(): Response<List<StatisticsResponse>>
}

