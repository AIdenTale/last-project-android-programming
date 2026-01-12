package com.example.lab_9.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.lab_9.models.AuthResponse
import com.example.lab_9.repository.HabitRepository
import com.example.lab_9.utils.TokenManager
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = HabitRepository()
    private val tokenManager = TokenManager(application)
    
    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState
    
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = repository.login(email, password)
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    tokenManager.saveToken(authResponse.token)
                    tokenManager.saveUserData(
                        authResponse.user.id, 
                        authResponse.user.email,
                        authResponse.user.username
                    )
                    _authState.value = AuthState.Success(authResponse)
                } else {
                    _authState.value = AuthState.Error("Неверный email или пароль")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Ошибка подключения: ${e.message}")
            }
        }
    }
    
    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = repository.register(username, email, password)
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    tokenManager.saveToken(authResponse.token)
                    tokenManager.saveUserData(
                        authResponse.user.id, 
                        authResponse.user.email,
                        authResponse.user.username
                    )
                    _authState.value = AuthState.Success(authResponse)
                } else {
                    val errorMessage = when {
                        response.code() == 409 -> "Пользователь с таким email уже существует"
                        response.code() == 400 -> "Неверные данные"
                        else -> "Ошибка регистрации"
                    }
                    _authState.value = AuthState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Ошибка подключения: ${e.message}")
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            tokenManager.clearToken()
            _authState.value = AuthState.LoggedOut
        }
    }
    
    fun checkAuth() {
        _authState.value = if (tokenManager.isLoggedIn()) {
            AuthState.Authenticated
        } else {
            AuthState.NotAuthenticated
        }
    }
}

sealed class AuthState {
    object Loading : AuthState()
    data class Success(val authResponse: AuthResponse) : AuthState()
    data class Error(val message: String) : AuthState()
    object LoggedOut : AuthState()
    object Authenticated : AuthState()
    object NotAuthenticated : AuthState()
}

