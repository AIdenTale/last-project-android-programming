package com.example.lab_9.repository

import com.example.lab_9.models.*
import com.example.lab_9.network.RetrofitClient
import retrofit2.Response

class HabitRepository {
    
    private val api = RetrofitClient.api
    
    // Auth
    suspend fun register(username: String, email: String, password: String): Response<AuthResponse> {
        return api.register(RegisterRequest(username, email, password))
    }
    
    suspend fun login(email: String, password: String): Response<AuthResponse> {
        return api.login(LoginRequest(email, password))
    }
    
    suspend fun getProfile(): Response<User> {
        return api.getProfile()
    }
    
    // Habits
    suspend fun getHabits(): Response<List<Habit>> {
        return api.getHabits()
    }
    
    suspend fun getHabit(habitId: Int): Response<Habit> {
        return api.getHabit(habitId)
    }
    
    suspend fun createHabit(habit: CreateHabitRequest): Response<Habit> {
        return api.createHabit(habit)
    }
    
    suspend fun updateHabit(habitId: Int, habit: UpdateHabitRequest): Response<Habit> {
        return api.updateHabit(habitId, habit)
    }
    
    suspend fun deleteHabit(habitId: Int): Response<Unit> {
        return api.deleteHabit(habitId)
    }
    
    // Logs
    suspend fun logHabit(habitId: Int, date: String, completed: Boolean, note: String? = null): Response<HabitLog> {
        return api.logHabit(habitId, LogHabitRequest(date, completed, note))
    }
    
    suspend fun getHabitLogs(habitId: Int, startDate: String? = null, endDate: String? = null): Response<List<HabitLog>> {
        return api.getHabitLogs(habitId, startDate, endDate)
    }
    
    suspend fun deleteLog(habitId: Int, logId: Int): Response<Unit> {
        return api.deleteLog(habitId, logId)
    }
    
    // Statistics
    suspend fun getHabitStatistics(habitId: Int): Response<StatisticsResponse> {
        return api.getHabitStatistics(habitId)
    }
    
    suspend fun getAllStatistics(): Response<List<StatisticsResponse>> {
        return api.getAllStatistics()
    }
}

