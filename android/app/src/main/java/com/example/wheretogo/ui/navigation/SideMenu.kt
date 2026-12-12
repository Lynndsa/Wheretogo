package com.example.wheretogo.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.example.wheretogo.ui.theme.AppDimens
import com.example.wheretogo.ui.theme.AppShapes
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.MenuDividerColor
import com.example.wheretogo.ui.theme.MenuItemTextStyle
import com.example.wheretogo.ui.theme.MenuPanelColor
import com.example.wheretogo.ui.theme.MenuScrimColor
import com.example.wheretogo.ui.theme.MenuSectionTextStyle
import com.example.wheretogo.ui.theme.MenuSelectedColor
import com.example.wheretogo.ui.theme.MenuSelectedContentColor
import com.example.wheretogo.ui.theme.MenuTitleStyle

// Модель пункта меню: подпись, маршрут навигации и иконка.
private data class MenuItemData(val title: String, val route: String, val icon: ImageVector)

// Пункты меню сгруппированы по назначению.
private val profileItem = MenuItemData("Профиль", Destination.Profile.route, Icons.Default.Person)
// Раздел просмотра города.
private val exploreItems = listOf(
    MenuItemData("Карта", Destination.Map.route, Icons.Default.LocationOn),
    MenuItemData("Достопримечательности", Destination.Places.route, Icons.Default.Place),
    MenuItemData("Избранное", Destination.Wishlist.route, Icons.Default.FavoriteBorder)
)
// Раздел работы с маршрутами.
private val routeItems = listOf(
    MenuItemData("Мои маршруты", Destination.MyRoutes.route, Icons.Default.List),
    MenuItemData("Готовые маршруты", Destination.ReadyRoutes.route, Icons.Default.Star),
    MenuItemData("Создать маршрут", Destination.AddRoute.route, Icons.Default.Add)
)
// Настройки размещаются отдельно внизу панели.
private val settingsItem = MenuItemData("Настройки", Destination.Settings.route, Icons.Default.Settings)

// Боковая панель поверх текущего экрана.
@Composable
fun SideMenu(
    visible: Boolean,
    onDismiss: () -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    currentRoute: String? = null
) {
    // Системная кнопка «Назад» закрывает открытое меню.
    BackHandler(enabled = visible, onBack = onDismiss)
    // Для вложенных экранов выделяем соответствующий основной раздел.
    val selectedRoute = when (currentRoute) {
        Destination.AttractionDetails.route -> Destination.Places.route
        Destination.RouteDetails.route, "route_attraction/{placeId}" -> Destination.MyRoutes.route
        else -> currentRoute
    }
    Box(modifier = modifier.fillMaxSize()) {
        // Затемнение экрана: нажатие вне панели закрывает меню.
        AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxSize().background(MenuScrimColor).clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, onClick = onDismiss
            ))
        }
        // Панель выезжает слева; размеры и цвета берутся из общей темы.
        AnimatedVisibility(visible, enter = slideInHorizontally { -it },
            exit = slideOutHorizontally { -it }) {
            Column(
                modifier = Modifier.fillMaxHeight().fillMaxWidth(AppDimens.MenuWidthFraction)
                    .background(MenuPanelColor).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null, onClick = {}
                    ).statusBarsPadding().navigationBarsPadding()
                    .padding(horizontal = AppDimens.MenuHorizontalPadding)
            ) {
                // Шапка меню с названием приложения и кнопкой закрытия.
                Row(Modifier.fillMaxWidth().height(AppDimens.MenuHeaderHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.MenuItemSpacing)) {
                    Icon(Icons.Default.LocationOn, null, tint = ButtonColor,
                        modifier = Modifier.size(AppDimens.MenuIconSize))
                    Text("WhereToGo", style = MenuTitleStyle, modifier = Modifier.weight(1f),
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "Закрыть меню", tint = ButtonColor)
                    }
                }
                // Прокручиваемая область основных разделов.
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.MenuItemSpacing)) {
                    MenuEntry(profileItem, selectedRoute, onItemClick)
                    MenuSection("ИССЛЕДУЙ ГОРОД", exploreItems, selectedRoute, onItemClick)
                    MenuSection("МАРШРУТЫ", routeItems, selectedRoute, onItemClick)
                }
                // Настройки остаются внизу независимо от прокрутки.
                HorizontalDivider(color = MenuDividerColor)
                MenuEntry(settingsItem, selectedRoute, onItemClick)
                Spacer(Modifier.height(AppDimens.MenuItemSpacing))
            }
        }
    }
}

// Общий компонент группы пунктов с заголовком и разделителем.
@Composable
private fun MenuSection(title: String, items: List<MenuItemData>, selectedRoute: String?,
                        onItemClick: (String) -> Unit) {
    Spacer(Modifier.height(AppDimens.MenuSectionSpacing))
    HorizontalDivider(color = MenuDividerColor)
    Text(title, style = MenuSectionTextStyle,
        modifier = Modifier.padding(vertical = AppDimens.MenuItemSpacing))
    items.forEach { MenuEntry(it, selectedRoute, onItemClick) }
}

// Общий компонент пункта меню с выделением активного маршрута.
@Composable
private fun MenuEntry(item: MenuItemData, selectedRoute: String?, onItemClick: (String) -> Unit) {
    // Определяем состояние выбора и соответствующий цвет содержимого.
    val selected = item.route == selectedRoute
    val contentColor = if (selected) MenuSelectedContentColor else ButtonColor
    NavigationDrawerItem(
        label = { Text(item.title, style = MenuItemTextStyle.copy(color = contentColor),
            maxLines = 2, overflow = TextOverflow.Ellipsis) },
        selected = selected,
        onClick = { onItemClick(item.route) },
        icon = { Icon(item.icon, null, tint = contentColor,
            modifier = Modifier.size(AppDimens.MenuIconSize)) },
        shape = AppShapes.MenuItem,
        modifier = Modifier.fillMaxWidth().heightIn(min = AppDimens.MenuItemHeight),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MenuSelectedColor,
            unselectedContainerColor = MenuPanelColor,
            selectedIconColor = MenuSelectedContentColor,
            unselectedIconColor = ButtonColor,
            selectedTextColor = MenuSelectedContentColor,
            unselectedTextColor = ButtonColor
        )
    )
}
