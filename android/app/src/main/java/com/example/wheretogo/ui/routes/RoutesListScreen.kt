package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wheretogo.data.model.RouteData
import com.example.wheretogo.ui.theme.*

@Composable
fun RouteListScreen(
    viewModel: RoutesViewModel = viewModel(),
    onRouteClick: (RouteData) -> Unit = {}
) {
    // Создание маршрута доступно из бокового меню, поэтому отдельной кнопки здесь нет.
    Column(Modifier.fillMaxSize().background(BackgroundColor)) {
        viewModel.deletionError?.let { message ->
            Snackbar(
                modifier = Modifier.padding(AppDimens.RouteListPadding),
                action = { TextButton(onClick = viewModel::dismissDeletionError) {
                    Text("Закрыть", color = BackgroundColor)
                } },
                containerColor = ErrorColor,
                contentColor = BackgroundColor
            ) { Text(message) }
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            when {
                viewModel.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center), color = ButtonColor
                )
                // При ошибке сохраняем возможность повторной загрузки.
                viewModel.errorMessage != null -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(AppDimens.RouteListPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppDimens.RouteSpacing)
                ) {
                    Text(viewModel.errorMessage.orEmpty(), style = RouteEmptyTextStyle, color = ErrorColor)
                    Button(onClick = { viewModel.loadRoutes() }, colors = primaryButtonColors(), shape = AppShapes.Button) {
                        Text("Повторить", style = ProfileButtonStyle)
                    }
                }
                viewModel.routes.isEmpty() -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(AppDimens.RouteListPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppDimens.RouteSpacing)
                ) {
                    Icon(Icons.Default.Route, null, Modifier.size(AppDimens.RouteEmptyIcon), tint = ButtonColor)
                    Text("У вас пока нет маршрутов", style = RouteEmptyTitleStyle)
                    Text("Откройте меню и выберите «Создать маршрут», чтобы спланировать прогулку.", style = RouteEmptyTextStyle)
                }
                // Стабильные ключи сохраняют идентичность карточек при обновлении списка.
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppDimens.RouteListPadding),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.RouteSpacing)
                ) {
                    item { Text("Ваши прогулки · ${viewModel.routes.size}", style = RouteMetaStyle) }
                    items(viewModel.routes, key = { it.id }) { route ->
                        RouteScreen(route, Modifier.clickable { onRouteClick(route) },
                            completed = viewModel.isRouteCompleted(route.id))
                    }
                }
            }
        }
    }
}
