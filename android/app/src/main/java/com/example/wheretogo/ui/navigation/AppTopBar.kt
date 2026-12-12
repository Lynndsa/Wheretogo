package com.example.wheretogo.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.example.wheretogo.ui.theme.AppDimens
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.TopBarTitleStyle

// Общая верхняя панель авторизованных экранов.
@Composable
fun AppTopBar(title: String, onMenuClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(AppDimens.TopBarHeight)
            .background(BackgroundColor)
    ) {
        // Кнопка открытия бокового меню.
        IconButton(onClick = onMenuClick, modifier = Modifier.align(Alignment.CenterStart)
            .size(AppDimens.MenuTouchSize)) {
            Icon(Icons.Default.Menu, "Меню", tint = ButtonColor,
                modifier = Modifier.size(AppDimens.TopBarIconSize))
        }
        // Заголовок центрируется, а боковые отступы защищают его от наложения на кнопку.
        Text(title, style = TopBarTitleStyle, maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.Center)
                .padding(horizontal = AppDimens.MenuTouchSize))
    }
}
