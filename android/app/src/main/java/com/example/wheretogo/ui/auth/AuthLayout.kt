package com.example.wheretogo.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.wheretogo.ui.theme.AppDimens
import com.example.wheretogo.ui.theme.AppShapes
import com.example.wheretogo.ui.theme.AuthBrandStyle
import com.example.wheretogo.ui.theme.AuthTitleStyle
import com.example.wheretogo.ui.theme.AuthSubtitleStyle
import com.example.wheretogo.ui.theme.AuthFieldStyle
import com.example.wheretogo.ui.theme.AuthLinkStyle
import com.example.wheretogo.ui.theme.AuthErrorStyle
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.SurfaceColor
import com.example.wheretogo.ui.theme.ProfileButtonStyle
import com.example.wheretogo.ui.theme.customTextFieldColors
import com.example.wheretogo.ui.theme.primaryButtonColors

/** Общая оболочка форм: фирменный блок и прокручиваемая карточка. */
@Composable
internal fun AuthLayout(title: String, subtitle: String, compact: Boolean, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundColor)
            .imePadding().verticalScroll(rememberScrollState()).padding(AppDimens.AuthPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppDimens.AuthSpacing)
    ) {
        Box(
            modifier = Modifier.size(if (compact) AppDimens.AuthCompactLogoSize else AppDimens.AuthLogoSize)
                .background(ButtonColor, AppShapes.Card),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Place, null, tint = SurfaceColor, modifier = Modifier.size(AppDimens.AuthIconSize))
        }
        Text("WhereToGo", style = AuthBrandStyle)
        if (!compact) Text("Открывай город по-новому", style = AuthSubtitleStyle)
        Surface(shape = AppShapes.Card, color = SurfaceColor, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(AppDimens.AuthPadding), verticalArrangement = Arrangement.spacedBy(AppDimens.AuthSpacing)) {
                Text(title, style = AuthTitleStyle)
                Text(subtitle, style = AuthSubtitleStyle)
                content()
            }
        }
    }
}

/** Поле ввода с ошибкой ViewModel и подходящей клавиатурой. */
@Composable
internal fun AuthField(
    value: String, onChange: (String) -> Unit, label: String, error: String?,
    icon: ImageVector, enabled: Boolean, keyboardType: KeyboardType = KeyboardType.Text
) {
    // Видимость хранится отдельно для каждого поля пароля.
    var visible by remember { mutableStateOf(false) }
    val password = keyboardType == KeyboardType.Password
    OutlinedTextField(
        value = value, onValueChange = onChange, enabled = enabled,
        label = { Text(label, style = AuthFieldStyle) },
        leadingIcon = { Icon(icon, null, tint = ButtonColor) },
        trailingIcon = if (password) {
            {
                IconButton(onClick = { visible = !visible }) {
                    Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        if (visible) "Скрыть пароль" else "Показать пароль", tint = ButtonColor)
                }
            }
        } else null,
        visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true, isError = error != null,
        supportingText = if (error != null) { { Text(error, style = AuthErrorStyle) } } else null,
        shape = AppShapes.InputField, colors = customTextFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

/** Блокирует повторную отправку формы, пока выполняется запрос. */
@Composable
internal fun AuthSubmit(label: String, loading: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = !loading, shape = AppShapes.Button,
        colors = primaryButtonColors(), modifier = Modifier.fillMaxWidth().heightIn(min = AppDimens.AuthButtonHeight)) {
        if (loading) CircularProgressIndicator(modifier = Modifier.size(AppDimens.AuthProgressSize), color = ButtonColor)
        else Text(label, style = ProfileButtonStyle)
    }
}

/** Переход между входом и регистрацией. */
@Composable
internal fun AuthSwitch(hint: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(hint, style = AuthSubtitleStyle)
        TextButton(onClick = onClick, enabled = enabled) { Text(label, style = AuthLinkStyle) }
    }
}
