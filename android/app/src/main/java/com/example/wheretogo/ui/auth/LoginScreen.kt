package com.example.wheretogo.ui.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wheretogo.data.remote.dto.LoginResponse
import com.example.wheretogo.ui.theme.AuthErrorStyle

/** Экран входа. Проверка данных и запрос остаются в LoginViewModel. */
@Composable
fun LoginWindow(
    onRedistrationClick: () -> Unit,
    onLoginSuccess: (LoginResponse) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    // Пароль хранится только в локальном состоянии, не в сохранённом состоянии экрана.
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val enabled = !viewModel.isLoading

    AuthLayout("С возвращением!", "Войдите в свой аккаунт", compact = false) {
        AuthField(name, { name = it; viewModel.onLoginChanged(it) },
            "Логин", viewModel.loginError, Icons.Default.Person, enabled)
        AuthField(password, { password = it; viewModel.onPasswordChanged(it) },
            "Пароль", viewModel.passwordError, Icons.Default.Lock, enabled, KeyboardType.Password)
        // Общая ошибка запроса не относится к конкретному полю.
        viewModel.error?.let { Text(it, style = AuthErrorStyle) }
        AuthSubmit("Войти", viewModel.isLoading) {
            viewModel.login(
                name,
                password,
                onSuccess = onLoginSuccess
            )
        }
        AuthSwitch("Нет аккаунта?", "Зарегистрироваться", enabled, onRedistrationClick)
    }
}
