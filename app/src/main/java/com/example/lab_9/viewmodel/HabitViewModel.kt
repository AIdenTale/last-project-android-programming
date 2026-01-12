package com.example.lab_9.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.lab_9.models.CreateHabitRequest
import com.example.lab_9.models.Habit
import com.example.lab_9.models.UpdateHabitRequest
import com.example.lab_9.repository.HabitRepository
import kotlinx.coroutines.launch

class HabitViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = HabitRepository()
    
    private val _habitsState = MutableLiveData<HabitsState>()
    val habitsState: LiveData<HabitsState> = _habitsState
    
    private val _habitActionState = MutableLiveData<HabitActionState>()
    val habitActionState: LiveData<HabitActionState> = _habitActionState
    
    fun loadHabits() {
        viewModelScope.launch {
            _habitsState.value = HabitsState.Loading
            try {
                val response = repository.getHabits()
                if (response.isSuccessful && response.body() != null) {
                    _habitsState.value = HabitsState.Success(response.body()!!)
                } else {
                    _habitsState.value = HabitsState.Error("Не удалось загрузить привычки")
                }
            } catch (e: Exception) {
                _habitsState.value = HabitsState.Error("Ошибка: ${e.message}")
            }
        }
    }
    
    fun createHabit(
        title: String,
        description: String?,
        color: String?,
        icon: String?,
        frequency: String,
        targetDays: Int,
        reminderTime: String?
    ) {
        viewModelScope.launch {
            _habitActionState.value = HabitActionState.Loading
            try {
                val request = CreateHabitRequest(
                    title = title,
                    description = description,
                    color = color,
                    icon = icon,
                    frequency = frequency,
                    target_days = targetDays,
                    reminder_time = reminderTime
                )
                val response = repository.createHabit(request)
                if (response.isSuccessful && response.body() != null) {
                    _habitActionState.value = HabitActionState.Created(response.body()!!)
                    loadHabits() // Обновляем список
                } else {
                    _habitActionState.value = HabitActionState.Error("Не удалось создать привычку")
                }
            } catch (e: Exception) {
                _habitActionState.value = HabitActionState.Error("Ошибка: ${e.message}")
            }
        }
    }
    
    fun updateHabit(habitId: Int, updates: UpdateHabitRequest) {
        viewModelScope.launch {
            _habitActionState.value = HabitActionState.Loading
            try {
                val response = repository.updateHabit(habitId, updates)
                if (response.isSuccessful && response.body() != null) {
                    _habitActionState.value = HabitActionState.Updated(response.body()!!)
                    loadHabits()
                } else {
                    _habitActionState.value = HabitActionState.Error("Не удалось обновить привычку")
                }
            } catch (e: Exception) {
                _habitActionState.value = HabitActionState.Error("Ошибка: ${e.message}")
            }
        }
    }
    
    fun deleteHabit(habitId: Int) {
        viewModelScope.launch {
            _habitActionState.value = HabitActionState.Loading
            try {
                val response = repository.deleteHabit(habitId)
                if (response.isSuccessful) {
                    _habitActionState.value = HabitActionState.Deleted
                    loadHabits()
                } else {
                    _habitActionState.value = HabitActionState.Error("Не удалось удалить привычку")
                }
            } catch (e: Exception) {
                _habitActionState.value = HabitActionState.Error("Ошибка: ${e.message}")
            }
        }
    }
    
    fun logHabit(habitId: Int, date: String, completed: Boolean, note: String? = null) {
        viewModelScope.launch {
            try {
                val response = repository.logHabit(habitId, date, completed, note)
                if (response.isSuccessful) {
                    _habitActionState.value = HabitActionState.Logged
                    loadHabits()
                } else {
                    _habitActionState.value = HabitActionState.Error("Не удалось отметить выполнение")
                }
            } catch (e: Exception) {
                _habitActionState.value = HabitActionState.Error("Ошибка: ${e.message}")
            }
        }
    }
}

sealed class HabitsState {
    object Loading : HabitsState()
    data class Success(val habits: List<Habit>) : HabitsState()
    data class Error(val message: String) : HabitsState()
}

sealed class HabitActionState {
    object Loading : HabitActionState()
    data class Created(val habit: Habit) : HabitActionState()
    data class Updated(val habit: Habit) : HabitActionState()
    object Deleted : HabitActionState()
    object Logged : HabitActionState()
    data class Error(val message: String) : HabitActionState()
}

