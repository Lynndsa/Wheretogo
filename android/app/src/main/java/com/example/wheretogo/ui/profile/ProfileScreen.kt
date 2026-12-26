package com.example.wheretogo.ui.profile

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wheretogo.BuildConfig
import com.example.wheretogo.R
import com.example.wheretogo.data.remote.dto.ProfileUpdateRequest
import com.example.wheretogo.ui.theme.*


@Composable
fun ProfileScreen(
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current

    val profileSettings = remember(context) {
        context.getSharedPreferences("profile_settings", Context.MODE_PRIVATE)
    }

    var showContacts by remember {
        mutableStateOf(profileSettings.getBoolean("show_contacts", true))
    }

    LaunchedEffect(showContacts) {
        Log.i(
            "PROFILE_CONFIG",
            "version=${BuildConfig.VERSION_NAME} show_contacts=$showContacts"
        )
    }

    // Загружаем профиль при открытии экрана.
    LaunchedEffect(Unit) { viewModel.loadProfile() }
    val profile = viewModel.profile
    val isLoading = viewModel.isLoading
    val error = viewModel.error
    var login by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var middleName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var saveMessage by remember { mutableStateOf("") }
    var confirmLogout by remember { mutableStateOf(false) }

    // Заполняем форму данными, полученными от ViewModel.
    LaunchedEffect(profile) {
        profile?.let {
            login = it.login
            firstName = it.name
            lastName = it.lastname ?: ""
            middleName = it.surname ?: ""
            phone = "+" + it.phonenumber.removePrefix("+")
            email = it.email
        }
    }
    val enabled = profile != null && !isLoading
    val name = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ")

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundColor)
            .verticalScroll(rememberScrollState()).padding(AppDimens.ProfilePadding),
        verticalArrangement = Arrangement.spacedBy(AppDimens.FieldSpacing)
    ) {
        // Шапка личного кабинета.
        Surface(shape = AppShapes.Card, color = RouteCardColor, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(AppDimens.ProfileCardPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppDimens.ProfileSpacing)
            ) {
                Image(
                    painter = painterResource(R.drawable.avatar),
                    contentDescription = "Аватар",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(AppDimens.ProfileAvatarSize).clip(AppShapes.Avatar)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(name.ifBlank { "Личный кабинет" }, style = ProfileNameStyle)
                    if (profile != null && profile.login.isNotBlank()) {
                        Text("@${profile.login}", style = ProfileMutedStyle)
                    }
                }
            }
        }
        if (isLoading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ButtonColor)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Показывать контактные данные",
                modifier = Modifier.weight(1f),
                style = ProfileLabelStyle
            )
            Switch(
                checked = showContacts,
                onCheckedChange = { checked ->
                    profileSettings.edit()
                        .putBoolean("show_contacts", checked)
                        .apply()
                    showContacts = checked
                }
            )
        }
        // Разделяем поля по назначению, не меняя формат запроса к серверу.
        ProfileSection("Личные данные") {
            ProfileField(
                login, { login = it; saveMessage = ""; viewModel.onFieldChanged(ProfileInput.LOGIN) },
                ProfileInput.LOGIN, viewModel.fieldErrors, "Логин", enabled
            )
            ProfileField(
                firstName, { firstName = it; saveMessage = ""; viewModel.onFieldChanged(ProfileInput.NAME) },
                ProfileInput.NAME, viewModel.fieldErrors, "Имя", enabled
            )
            ProfileField(
                lastName, { lastName = it; saveMessage = ""; viewModel.onFieldChanged(ProfileInput.LASTNAME) },
                ProfileInput.LASTNAME, viewModel.fieldErrors, "Фамилия", enabled
            )
            ProfileField(
                middleName, { middleName = it; saveMessage = ""; viewModel.onFieldChanged(ProfileInput.SURNAME) },
                ProfileInput.SURNAME, viewModel.fieldErrors, "Отчество", enabled
            )
        }
        if (showContacts) {
            ProfileSection("Контактные данные") {
                ProfileField(
                    phone, { phone = it; saveMessage = ""; viewModel.onFieldChanged(ProfileInput.PHONE) },
                    ProfileInput.PHONE, viewModel.fieldErrors, "Номер телефона", enabled, KeyboardType.Phone
                )
                ProfileField(
                    email, { email = it; saveMessage = ""; viewModel.onFieldChanged(ProfileInput.EMAIL) },
                    ProfileInput.EMAIL, viewModel.fieldErrors, "Почта", enabled, KeyboardType.Email
                )
            }
        }
        error?.let { Text(it, style = exceptionTypeErrorStyle) }
        if (saveMessage.isNotBlank()) Text(saveMessage, style = ProfileSectionStyle)
        // Сохраняем изменения через существующую ViewModel.
        Button(
            onClick = {
                saveMessage = ""
                val request = ProfileUpdateRequest(
                    login = login, name = firstName, lastname = lastName,
                    surname = middleName, phonenumber = phone, email = email
                )
                viewModel.updateProfile(context, request) { saveMessage = "Изменения сохранены!" }
            },
            enabled = enabled,
            shape = AppShapes.Button,
            colors = primaryButtonColors(),
            modifier = Modifier.fillMaxWidth().heightIn(min = AppDimens.ProfileButtonHeight)
        ) { Text("Сохранить изменения", style = ProfileButtonStyle) }
        TextButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Выйти из аккаунта", style = ProfileLogoutStyle)
        }
    }
    // Подтверждение защищает от случайного выхода из аккаунта.
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Выйти из аккаунта?", style = ProfileSectionStyle) },
            text = { Text("Для возвращения потребуется снова войти.", style = ProfileLabelStyle) },
            containerColor = BackgroundColor,
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; onLogout() }) {
                    Text("Выйти", style = ProfileLogoutStyle)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Отмена", style = ProfileLabelStyle) }
            }
        )
    }
}

// Общая карточка группы полей профиля.
@Composable
private fun ProfileSection(title: String, content: @Composable () -> Unit) {
    Surface(shape = AppShapes.Card, color = SurfaceColor, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(AppDimens.ProfileCardPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.ProfileSpacing)
        ) {
            Text(title, style = ProfileSectionStyle)
            content()
        }
    }
}

// Единое оформление всех полей, включая клавиатуру телефона и почты.
@Composable
private fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    field: ProfileInput,
    errors: Map<ProfileInput, String>,
    label: String,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = ProfileLabelStyle) },
        isError = field in errors,
        supportingText = { Text(errors[field] ?: field.hint) },
        enabled = enabled,
        shape = AppShapes.InputField,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        colors = customTextFieldColors()
    )
}
