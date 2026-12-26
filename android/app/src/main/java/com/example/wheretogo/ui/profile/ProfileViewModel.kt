package com.example.wheretogo.ui.profile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wheretogo.data.local.SessionManager
import com.example.wheretogo.data.remote.RetrofitClient
import com.example.wheretogo.data.remote.dto.ProfileResponse
import com.example.wheretogo.data.remote.dto.ProfileUpdateRequest
import com.example.wheretogo.ui.auth.validation.UserValidator
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import java.io.IOException
import retrofit2.Response
import android.util.Log

enum class ProfileInput(val hint: String) {
    LOGIN("От 3 до 20 русских или английских букв"),
    NAME("От 3 до 20 русских или английских букв"),
    LASTNAME("До 50 символов, необязательно"),
    SURNAME("До 50 символов, необязательно"),
    PHONE("11 цифр, например +79001234567"),
    EMAIL("До 150 символов")
}

class ProfileViewModel : ViewModel() {

    var profile by mutableStateOf<ProfileResponse?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set
    var fieldErrors by mutableStateOf<Map<ProfileInput, String>>(emptyMap())
        private set


    fun onFieldChanged(field: ProfileInput) {
        fieldErrors = fieldErrors - field
        error = null
    }

    private fun validate(request: ProfileUpdateRequest): Map<ProfileInput, String> = buildMap {

        UserValidator.validateLogin(request.login)?.let { put(ProfileInput.LOGIN, it) }
        UserValidator.validateName(request.name)?.let { put(ProfileInput.NAME, it) }
        UserValidator.validateLastName(request.lastname)?.let { put(ProfileInput.LASTNAME, it) }
        UserValidator.validateSurname(request.surname)?.let { put(ProfileInput.SURNAME, it) }
        UserValidator.validatePhone(request.phonenumber)?.let { put(ProfileInput.PHONE, it) }
        UserValidator.validateEmail(request.email)?.let { put(ProfileInput.EMAIL, it) }
    }

    private fun showError(response: Response<*>, fallback: String) {
        if (response.code() !in 400..499) {
            error = fallback
            return
        }
        val body = response.errorBody()?.string().orEmpty()
        val json = runCatching { JSONObject(body) }.getOrNull()
        val code = json?.optString("code")
        val message = json?.optString("message").orEmpty().ifBlank { fallback }
        val field = when (code) {
            "LOGIN_ERROR", "INVALID_LOGIN" -> ProfileInput.LOGIN
            "PHONE_ERROR", "INVALID_PHONENUMBER" -> ProfileInput.PHONE
            "EMAIL_ERROR", "INVALID_EMAIL" -> ProfileInput.EMAIL
            "INVALID_NAME" -> ProfileInput.NAME
            "INVALID_LASTNAME" -> ProfileInput.LASTNAME
            "INVALID_SURNAME" -> ProfileInput.SURNAME
            else -> null
        }
        if (field != null) {
            fieldErrors = mapOf(field to message)
        } else {
            error = when (code) {
                "EMPTY_FIELD", "USER_NOT_FOUND", "PROFILE_NOT_FOUND", "VALIDATION_ERROR" -> message
                else -> fallback
            }
        }
    }

    // Получение профиля авторизованного пользователя
    // Получение профиля авторизованного пользователя
    fun loadProfile() {
        performRequest("Не удалось загрузить профиль. Попробуйте ещё раз.") {

            val response = RetrofitClient.apiService.getProfile()
            Log.i("PROFILE_DIAG", "operation=load http=${response.code()}")

            if (response.isSuccessful) {
                profile = response.body()

                if (profile == null) {
                    error = "Сервер не вернул данные профиля"
                }
            } else {
                showError(
                    response,
                    "Не удалось загрузить профиль. Попробуйте ещё раз."
                )
            }
        }
    }

    // Обновление профиля авторизованного пользователя
    fun updateProfile(
        context: Context,
        request: ProfileUpdateRequest,
        onSuccess: () -> Unit = {}
    ) {
        error = null
        val trimmed = request.copy(
            lastname = request.lastname?.trim(),
            surname = request.surname?.trim(),
            email = request.email.trim()
        )
        fieldErrors = validate(trimmed)
        if (fieldErrors.isNotEmpty()) {
            error = "Проверьте выделенные поля"
            return
        }

        val normalized = trimmed.copy(phonenumber = UserValidator.normalizePhone(trimmed.phonenumber))
        performRequest("Не удалось сохранить изменения. Попробуйте ещё раз.") {
            val response = RetrofitClient.apiService.updateProfile(normalized)

            if (!response.isSuccessful) {
                showError(response, "Не удалось сохранить изменения. Попробуйте ещё раз.")
                return@performRequest
            }

            val updated = response.body()

            if (updated == null) {
                error = "Не удалось получить обновлённый профиль"
                return@performRequest
            }

            profile = updated

            // Обновляем логин без изменения JWT-токена
            SessionManager.updateLogin(context, updated.login)

            onSuccess()
        }
    }

    private fun performRequest(
        fallback: String,
        action: suspend () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            error = null

            try {
                action()
            } catch (e: IOException) {
                Log.e(
                    "PROFILE_DIAG",
                    "event=io_failure type=${e.javaClass.simpleName}"
                )
                error = "Нет соединения с сервером. Проверьте интернет и попробуйте ещё раз."
            } catch (e: Exception) {
                Log.e(
                    "PROFILE_DIAG",
                    "event=unexpected_failure type=${e.javaClass.simpleName}"
                )
                error = fallback
            } finally {
                isLoading = false
            }
        }
    }
}
