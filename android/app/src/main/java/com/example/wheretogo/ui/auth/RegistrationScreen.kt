package com.example.wheretogo.ui.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wheretogo.ui.theme.AuthErrorStyle

/** Экран регистрации. Валидация и запрос выполняются в RegisterViewModel. */
@Composable
fun RegistrationWindow(
    onLoginClick: () -> Unit,
    onRegisterSuccess: (Long, String, String) -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    // Введённые данные передаются во ViewModel при отправке формы.
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val enabled = !viewModel.isLoading

    AuthLayout("Создайте аккаунт", "Начните открывать новые места", compact = true) {
        AuthField(name, { name = it; viewModel.onLoginChanged(it) },
            "Логин", viewModel.loginError, Icons.Default.Person, enabled)
        AuthField(number, { number = it; viewModel.onPhoneChanged(it) },
            "Номер телефона", viewModel.phoneError, Icons.Default.Phone, enabled, KeyboardType.Phone)
        AuthField(email, { email = it; viewModel.onEmailChanged(it) },
            "Электронная почта", viewModel.emailError, Icons.Default.Email, enabled, KeyboardType.Email)
        AuthField(password, { password = it; viewModel.onPasswordChanged(it) },
            "Пароль", viewModel.passwordError, Icons.Default.Lock, enabled, KeyboardType.Password)
        AuthField(confirmPassword, { confirmPassword = it; viewModel.onPasswordConfirmChanged(it) },
            "Повторите пароль", viewModel.confirmPasswordError, Icons.Default.Lock, enabled, KeyboardType.Password)
        viewModel.error?.let { Text(it, style = AuthErrorStyle) }
        // Сохраняем исходный контракт регистрации и переход после успеха.
        AuthSubmit("Зарегистрироваться", viewModel.isLoading) {
            viewModel.register(name, phone = number, email, password, confirmPassword,
                onSuccess = { idUser, login, token ->
                    onRegisterSuccess(idUser, login, token)
                })
        }
        AuthSwitch("Уже есть аккаунт?", "Войти", enabled, onLoginClick)
    }
}
