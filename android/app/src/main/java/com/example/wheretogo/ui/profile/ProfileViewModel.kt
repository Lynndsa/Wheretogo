package com.example.wheretogo.ui.profile

import android.content.Context
import android.util.Patterns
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
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import java.io.IOException
import retrofit2.Response

enum class ProfileInput(val hint: String) {
    LOGIN("От 3 до 20 символов, без цифр"),
    NAME("От 3 до 20 символов, без цифр"),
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

        val lettersOnly = Regex("^[a-zA-Zа-яА-ЯёЁ]+$")

        when {
            request.login.isBlank() ->
                put(ProfileInput.LOGIN, "Введите логин")
            request.login.length !in 3..20 ->
                put(ProfileInput.LOGIN, "Логин должен содержать от 3 до 20 символов")
            !request.login.matches(lettersOnly) ->
                put(ProfileInput.LOGIN, "Разрешены только русские и английские буквы")
        }

        when {
            request.name.isBlank() ->
                put(ProfileInput.NAME, "Введите имя")
            request.name.length !in 3..20 ->
                put(ProfileInput.NAME, "Имя должно содержать от 3 до 20 символов")
            !request.name.matches(lettersOnly) ->
                put(ProfileInput.NAME, "Имя может содержать только буквы")
        }

        if (request.lastname.orEmpty().length > 50) {
            put(ProfileInput.LASTNAME, "Фамилия не должна превышать 50 символов")
        }

        if (request.surname.orEmpty().length > 50) {
            put(ProfileInput.SURNAME, "Отчество не должно превышать 50 символов")
        }

        when {
            request.phonenumber.isBlank() ->
                put(ProfileInput.PHONE, "Введите номер телефона")
            !request.phonenumber.matches(Regex("[0-9]{11}")) ->
                put(ProfileInput.PHONE, "Введите 11 цифр, например +79001234567")
        }

        when {
            request.email.isBlank() ->
                put(ProfileInput.EMAIL, "Введите почту")
            request.email.length > 150 ->
                put(ProfileInput.EMAIL, "Почта не должна превышать 150 символов")
            !Patterns.EMAIL_ADDRESS.matcher(request.email).matches() ->
                put(ProfileInput.EMAIL, "Введите корректный адрес почты")
        }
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
                    showError(response, "Не удалось загрузить профиль. Попробуйте ещё раз.")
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
        error = null
        val normalized = request.copy(
            login = request.login.trim(),
            name = request.name.trim(),
            lastname = request.lastname?.trim(),
            surname = request.surname?.trim(),
            phonenumber = request.phonenumber.trim().removePrefix("+"),
            email = request.email.trim()
        )
        fieldErrors = validate(normalized)
        if (fieldErrors.isNotEmpty()) {
            error = "Проверьте выделенные поля"
            return
        }

        performRequest(context, "Не удалось сохранить изменения. Попробуйте ещё раз.") { idUser ->
            val response = RetrofitClient.apiService.updateProfile(idUser, normalized)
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
            SessionManager.saveSession(context, idUser, updated.login)
            onSuccess()
        }
    }

    private fun performRequest(context: Context, fallback: String, action: suspend (Long) -> Unit) {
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
                val idUser = SessionManager.getUserId(context).first()
                if (idUser == null) {
                    error = "Войдите в аккаунт заново"
                } else {
                    action(idUser)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                error = "Нет соединения с сервером. Проверьте интернет и попробуйте ещё раз."
            } catch (e: Exception) {
                error = fallback
            } finally {
                isLoading = false
            }
        }
    }
}
