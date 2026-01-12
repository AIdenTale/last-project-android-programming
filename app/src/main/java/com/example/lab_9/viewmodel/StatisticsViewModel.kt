package com.example.lab_9.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.lab_9.models.StatisticsResponse
import com.example.lab_9.repository.HabitRepository
import kotlinx.coroutines.launch

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = HabitRepository()
    
    private val _statisticsState = MutableLiveData<StatisticsState>()
    val statisticsState: LiveData<StatisticsState> = _statisticsState
    
    fun loadStatistics() {
        viewModelScope.launch {
            _statisticsState.value = StatisticsState.Loading
            try {
                val response = repository.getAllStatistics()
                if (response.isSuccessful && response.body() != null) {
                    _statisticsState.value = StatisticsState.Success(response.body()!!)
                } else {
                    _statisticsState.value = StatisticsState.Error("Не удалось загрузить статистику")
                }
            } catch (e: Exception) {
                _statisticsState.value = StatisticsState.Error("Ошибка: ${e.message}")
            }
        }
    }
    
    fun loadHabitStatistics(habitId: Int) {
        viewModelScope.launch {
            _statisticsState.value = StatisticsState.Loading
            try {
                val response = repository.getHabitStatistics(habitId)
                if (response.isSuccessful && response.body() != null) {
                    _statisticsState.value = StatisticsState.HabitStatSuccess(response.body()!!)
                } else {
                    _statisticsState.value = StatisticsState.Error("Не удалось загрузить статистику")
                }
            } catch (e: Exception) {
                _statisticsState.value = StatisticsState.Error("Ошибка: ${e.message}")
            }
        }
    }
}

sealed class StatisticsState {
    object Loading : StatisticsState()
    data class Success(val statistics: List<StatisticsResponse>) : StatisticsState()
    data class HabitStatSuccess(val statistics: StatisticsResponse) : StatisticsState()
    data class Error(val message: String) : StatisticsState()
}

