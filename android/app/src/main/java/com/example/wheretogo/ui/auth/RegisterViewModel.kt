package com.example.wheretogo.ui.auth

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wheretogo.data.remote.RetrofitClient
import com.example.wheretogo.data.remote.dto.LoginResponse
import com.example.wheretogo.data.remote.dto.RegisterRequest
import com.example.wheretogo.ui.auth.validation.UserValidator
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException

/**
 * ViewModel экрана регистрации ([RegistrationWindow] в RegistrationScreen.kt).
 *
 * ## Что делает
 * 1. Локально проверяет все пять полей формы и записывает тексты ошибок в состояния.
 * 2. Если ошибок нет — отправляет запрос регистрации на сервер (RetrofitClient.apiService.register).
 * 3. Разбирает ответ: успех — вызывает колбэк; ошибка — раскладывает по полям по коду
 *    ошибки сервера.
 *
 * ## Как работает связь с экраном
 * Поля ошибок — Compose-состояния (mutableStateOf с `private set`): экран их читает и
 * автоматически перерисовывается, а менять их может только ViewModel.
 * Для каждого поля формы есть свой метод onXxxChanged, который экран вызывает при вводе
 * и который прячет устаревшую ошибку.
 *
 * ## Связанные файлы
 * - RegistrationScreen.kt — экран.
 * - LoginViewModel.kt — аналогичная ViewModel для входа (та же схема работы).
 * - UserValidator — общие проверки полей.
 */
class RegisterViewModel : ViewModel() {

    /** true, пока идёт запрос; экран по нему показывает индикатор вместо текста на кнопке. */
    var isLoading by mutableStateOf(false)
        private set

    /** Общая ошибка (не привязана к полю): VALIDATION_ERROR, сеть, неизвестный код. */
    var error by mutableStateOf<String?>(null)
        private set

    /** Ошибка поля «Имя». Называется loginError, т.к. сервер считает имя логином. */
    var loginError by mutableStateOf<String?>(null)
        private set

    /** Ошибка поля «Номер телефона». */
    var phoneError by mutableStateOf<String?>(null)
        private set

    /** Ошибка поля «Почта». */
    var emailError by mutableStateOf<String?>(null)
        private set

    /** Ошибка поля «Пароль». */
    var passwordError by mutableStateOf<String?>(null)
        private set

    /** Ошибка поля «Повторите пароль». */
    var confirmPasswordError by mutableStateOf<String?>(null)
        private set


    /**
     * Основной сценарий регистрации. Вызывается экраном по кнопке «Зарегистрироваться».
     *
     * @param name            имя (оно же логин)
     * @param phone           телефон как введён
     * @param email           почта
     * @param password        пароль
     * @param confirmPassword повтор пароля
     * @param onSuccess       колбэк успеха: (idUser, login) из ответа сервера; экран
     *                        пробрасывает их в onRegisterSuccess
     */


    fun register(
        name: String,
        phone: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: (LoginResponse) -> Unit
    ) {

        val address = email.trim()
        loginError = UserValidator.validateLogin(name)
        phoneError = UserValidator.validatePhone(phone)
        emailError = UserValidator.validateEmail(address)
        passwordError = UserValidator.validatePassword(password)
        confirmPasswordError = UserValidator.validateConfirmPassword(password, confirmPassword)

        // Сбрасываем общую ошибку прошлой попытки.
        error = null

        // Если есть ошибки — запрос не отправляем; экран покажет тексты под полями.
        if (
            loginError != null ||
            phoneError != null ||
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null
        ) {
            return
        }

        // ---------- Запрос на сервер ----------
        // Корутина привязана к жизни ViewModel и отменяется вместе с ней.
        viewModelScope.launch {
            isLoading = true

            try {
                val response = RetrofitClient.apiService.register(
                    RegisterRequest(
                        name,
                        UserValidator.normalizePhone(phone),
                        address,
                        password,
                        confirmPassword
                    )
                )

                if (response.isSuccessful) {
                    // HTTP 2xx: регистрация прошла.
                    val result = response.body()

                    if (result != null) {
                        // Отдаём id и логин наружу (экран -> навигация).
                        onSuccess(result)
                    } else {
                        error = "Не удалось зарегистрироваться. Попробуйте ещё раз."
                    }
                } else {
                    // Разбираем сообщения только для ошибок 4xx
                    if (response.code() !in 400..499) {
                        error = "Не удалось зарегистрироваться. Попробуйте ещё раз."
                        return@launch
                    }
                    // Читаем тело ответа только один раз (повторно поток прочитать нельзя).
                    val responseBody = response.errorBody()?.string().orEmpty()

                    // Не JSON или пустое тело — берём пустой объект, сработают запасные тексты.
                    val json = try {
                        JSONObject(responseBody)
                    } catch (e: Exception) {
                        JSONObject()
                    }

                    val code = json.optString("code")       // машинный код ошибки
                    val message = json.optString("message") // текст сервера (может быть пустым)

                    // По коду ошибки привязываем сообщение к нужному полю.
                    // message.ifBlank { ... } — если сервер текст не прислал, берём свой.
                    when (code) {

                        "LOGIN_ERROR",
                        "LOGIN_EXISTS" -> {
                            // Имя некорректно или уже занято -> под полем «Имя».
                            loginError = message.ifBlank {
                                "Это имя уже занято"
                            }
                        }

                        "EMAIL_ERROR",
                        "EMAIL_EXISTS" -> {
                            // Почта некорректна или уже зарегистрирована -> под полем «Почта».
                            emailError = message.ifBlank {
                                "Эта почта уже зарегистрирована"
                            }
                        }

                        "PHONE_ERROR",
                        "PHONE_EXISTS" -> {
                            // Телефон некорректен или уже зарегистрирован -> под полем «Номер телефона».
                            phoneError = message.ifBlank {
                                "Этот номер уже зарегистрирован"
                            }
                        }

                        "PASSWORD_ERROR",
                        "PASSWORD_MISMATCH" -> {
                            // Ошибка пароля показывается под полем подтверждения пароля.
                            confirmPasswordError = message.ifBlank {
                                "Пароли не совпадают"
                            }
                        }

                        "VALIDATION_ERROR" -> {
                            // Общая ошибка валидации на сервере -> общий текст внизу формы.
                            error = message.ifBlank {
                                "Проверьте правильность введённых данных"
                            }
                        }

                        else -> {
                            // Для неизвестных ошибок показываем общее сообщение
                            error = "Не удалось зарегистрироваться. Попробуйте ещё раз."
                        }
                    }
                }

            } catch (e: IOException) {
                // Сетевая проблема: нет интернета, таймаут, сервер недоступен.
                error = "Нет соединения с сервером. Проверьте интернет и попробуйте ещё раз."

            } catch (e: Exception) {
                error = "Что-то пошло не так"

            } finally {
                // Всегда (успех или ошибка) снимаем индикатор загрузки.
                isLoading = false
            }
        }
    }


    // ---------- Обработчики ввода ----------
    // Экран (RegistrationScreen.kt) вызывает их из onValueChange каждого поля. Они прячут
    // ошибку этого поля и общую ошибку, чтобы старый текст не висел после правки.
    // Параметр value сейчас не используется (задел под проверку «на лету»).

    /** Ввод в поле «Имя». */
    fun onLoginChanged(value: String) {
        loginError = null
        error = null
    }

    /** Ввод в поле «Пароль». */
    fun onPasswordChanged(value: String) {
        passwordError = null
        error = null
    }

    /** Ввод в поле «Номер телефона». */
    fun onPhoneChanged(value: String) {
        phoneError = null
        error = null
    }

    /** Ввод в поле «Почта». */
    fun onEmailChanged(value: String) {
        emailError = null
        error = null
    }

    /** Ввод в поле «Повторите пароль». */
    fun onPasswordConfirmChanged(value: String) {
        confirmPasswordError = null
        error = null
    }
}