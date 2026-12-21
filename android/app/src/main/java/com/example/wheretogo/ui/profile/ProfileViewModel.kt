package com.example.wheretogo.ui.profile

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wheretogo.data.local.SessionManager
import com.example.wheretogo.data.remote.RetrofitClient
import com.example.wheretogo.data.remote.dto.ProfileResponse
import com.example.wheretogo.data.remote.dto.ProfileUpdateRequest
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    var profile by mutableStateOf<ProfileResponse?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // Получение профиля авторизованного пользователя
    fun loadProfile() {
        viewModelScope.launch {
            isLoading = true
            error = null

            try {
                val response = RetrofitClient.apiService.getProfile()

                if (response.isSuccessful) {
                    profile = response.body()

                    if (profile == null) {
                        error = "Сервер не вернул данные профиля"
                    }
                } else {
                    error = "Не удалось загрузить профиль: ${response.code()}"
                }
            } catch (e: Exception) {
                Log.e("PROFILE_DEBUG", "Ошибка загрузки профиля", e)
                error = e.message ?: "Ошибка подключения к серверу"
            } finally {
                isLoading = false
            }
        }
    }

    // Обновление профиля авторизованного пользователя
    fun updateProfile(
        context: Context,
        request: ProfileUpdateRequest,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            isLoading = true
            error = null

            try {
                val response = RetrofitClient.apiService.updateProfile(
                    request = request
                )

                if (response.isSuccessful) {
                    val updatedProfile = response.body()

                    if (updatedProfile != null) {
                        profile = updatedProfile

                        // Обновляем логин пользователя в сохранённой сессии
                        SessionManager.updateLogin(
                            context,
                            updatedProfile.login
                        )

                        onSuccess()
                    } else {
                        error = "Сервер не вернул обновлённый профиль"
                    }
                } else {
                    error = "Ошибка обновления: HTTP ${response.code()} — ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                Log.e("PROFILE_DEBUG", "Ошибка обновления профиля", e)
                error = e.message ?: "Ошибка подключения к серверу"
            } finally {
                isLoading = false
            }
        }
    }
}