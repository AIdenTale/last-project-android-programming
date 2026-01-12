package com.example.lab_9.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {
    
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val EMAIL_KEY = stringPreferencesKey("email")
        private val USERNAME_KEY = stringPreferencesKey("username")
    }
    
    fun getToken(): String? = runBlocking {
        context.dataStore.data.first()[TOKEN_KEY]
    }
    
    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }
    
    suspend fun saveUserData(userId: Int, email: String, username: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId.toString()
            preferences[EMAIL_KEY] = email
            preferences[USERNAME_KEY] = username
        }
    }
    
    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(EMAIL_KEY)
            preferences.remove(USERNAME_KEY)
        }
    }
    
    fun isLoggedIn(): Boolean = !getToken().isNullOrEmpty()
    
    fun getUserId(): Int? = runBlocking {
        context.dataStore.data.first()[USER_ID_KEY]?.toIntOrNull()
    }
    
    fun getEmail(): String? = runBlocking {
        context.dataStore.data.first()[EMAIL_KEY]
    }
    
    fun getUsername(): String? = runBlocking {
        context.dataStore.data.first()[USERNAME_KEY]
    }
}

