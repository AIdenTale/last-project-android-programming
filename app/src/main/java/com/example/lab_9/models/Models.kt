package com.example.lab_9.models

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val created_at: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val user: User
)

data class Habit(
    val id: Int,
    val user_id: Int,
    val title: String,
    val description: String?,
    val color: String?,
    val icon: String?,
    val frequency: String,
    val target_days: Int,
    val reminder_time: String?,
    val is_active: Boolean,
    val created_at: String,
    val updated_at: String
)

data class CreateHabitRequest(
    val title: String,
    val description: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val frequency: String = "daily",
    val target_days: Int = 7,
    val reminder_time: String? = null
)

data class UpdateHabitRequest(
    val title: String? = null,
    val description: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val frequency: String? = null,
    val target_days: Int? = null,
    val reminder_time: String? = null,
    val is_active: Boolean? = null
)

data class HabitLog(
    val id: Int,
    val habit_id: Int,
    val date: String,
    val completed: Boolean,
    val note: String?,
    val created_at: String
)

data class LogHabitRequest(
    val date: String,
    val completed: Boolean,
    val note: String? = null
)

data class StatisticsResponse(
    val habit_id: Int,
    val habit_title: String,
    val total_days: Int,
    val completed_days: Int,
    val current_streak: Int,
    val longest_streak: Int,
    val completion_rate: Double,
    val recent_logs: List<HabitLog>
)

