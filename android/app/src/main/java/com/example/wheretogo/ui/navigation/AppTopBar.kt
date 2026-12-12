package com.example.wheretogo.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import com.example.wheretogo.ui.theme.AppShapes
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.RouteCardColor
import com.example.wheretogo.ui.theme.TopBarTitleStyle
import java.util.Locale

/** Общая верхняя панель авторизованных экранов. */
@Composable
fun AppTopBar(title: String, onMenuClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AppDimens.TopBarHeight)
            .background(BackgroundColor)
            .padding(horizontal = AppDimens.TopBarHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppDimens.TopBarSpacing)
    ) {
        // Кнопка бокового меню на фирменной светло-зелёной подложке.
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier
                .size(AppDimens.MenuTouchSize)
                .background(RouteCardColor, AppShapes.MenuItem)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Меню",
                tint = ButtonColor,
                modifier = Modifier.size(AppDimens.TopBarIconSize)
            )
        }

        // Старые заголовки из навигации переводим из верхнего регистра.
        // Заголовки в обычном регистре оставляем без изменений.
        val displayTitle = if (title == title.uppercase(Locale.ROOT)) {
            title.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
        } else {
            title
        }
        Text(
            text = displayTitle,
            style = TopBarTitleStyle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
