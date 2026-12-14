package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.example.wheretogo.data.model.RouteData
import com.example.wheretogo.ui.theme.*

// Общая карточка маршрута: оформление берётся из темы приложения.
@Composable
fun RouteScreen(route: RouteData, modifier: Modifier = Modifier, completed: Boolean = false) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        colors = CardDefaults.cardColors(
            containerColor = if (route.isSelected) RouteCardSelectedColor else SurfaceColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = AppElevation.CompactCard)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppDimens.RouteCardPadding),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.RouteSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(AppDimens.RouteIconContainer)
                    .background(RouteCardColor, AppShapes.MenuItem),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Route, contentDescription = null, tint = ButtonColor)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppDimens.RouteSmallSpacing)) {
                Text(route.title, style = RouteTitleStyle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                // Не показываем пустое описание и ограничиваем высоту длинного текста.
                if (route.description.isNotBlank()) {
                    Text(route.description, style = RouteDescriptionStyle, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
                if (completed) {
                    Text("✓ Маршрут пройден", color = ButtonColor, style = RouteMetaStyle)
                }
                Text("Мест: ${route.placeIds.size}", style = RouteMetaStyle)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ButtonColor)
        }
    }
}
