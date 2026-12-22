package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wheretogo.ui.theme.*

/** Из карточки места можно выбрать маршрут или создать новый с этим местом. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToRouteBottomSheet(
    placeId: Long,
    viewModel: RoutesViewModel,
    onDismiss: () -> Unit
) {
    var creating by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    val busy = viewModel.isMutating

    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = BackgroundColor,
        contentColor = ButtonColor,
        dragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(width = 32.dp, height = 4.dp)
                        .background(ButtonColor.copy(alpha = 0.6f), RoundedCornerShape(50))
                )
            }
        },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 16.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (creating) "Создание маршрута" else "Добавить в маршрут",
                style = RouteEmptyTitleStyle,
                modifier = Modifier.fillMaxWidth()
            )
            if (creating) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(100) },
                    supportingText = {
                        Text("Не более 100 символов (${name.length}/100)")
                    },
                    label = { Text("Название маршрута", style = TextStyle) },
                    textStyle = TextStyle,
                    shape = InputFieldShape,
                    colors = customTextFieldColors(),
                    singleLine = true,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        viewModel.createRoute(name.trim(), null, false, listOf(placeId), onDismiss)
                    },
                    enabled = name.isNotBlank() && !busy,
                    colors = primaryButtonColors(),
                    shape = AppShapes.Button,
                    modifier = Modifier.fillMaxWidth().height(AppDimens.ButtonHeight)
                ) { Text("Создать маршрут", style = ButtonTextStyle) }
                TextButton(onClick = { creating = false; viewModel.clearActionError() }, enabled = !busy, modifier = Modifier.align(Alignment.CenterHorizontally), colors = ButtonDefaults.textButtonColors(contentColor = ButtonColor)) {
                    Text("← Назад к списку", style = MenuItemTextStyle)
                }
            } else {
                when {
                    viewModel.isLoading -> CircularProgressIndicator(color = ButtonColor)
                    viewModel.errorMessage != null -> {
                        Text(viewModel.errorMessage.orEmpty())
                        TextButton(onClick = { viewModel.loadRoutes() }, enabled = !busy, colors = ButtonDefaults.textButtonColors(contentColor = ButtonColor)) {
                            Text("Повторить")
                        }
                    }
                    viewModel.routes.isEmpty() -> Text("У вас пока нет маршрутов")
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(viewModel.routes, key = { it.id }) { route ->
                            val alreadyAdded = placeId in route.placeIds
                            Column {
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable(enabled = !busy && !alreadyAdded) {
                                        viewModel.addPlace(route.id, placeId, onDismiss)
                                    },
                                    shape = AppShapes.Card,
                                    colors = CardDefaults.cardColors(containerColor = if (route.isSelected) RouteCardSelectedColor else RouteCardColor),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                        Text(route.title, style = RouteTitleStyle)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Мест: ${route.placeIds.size}", style = RouteMetaStyle)
                                    }
                                }
                                if (alreadyAdded) {
                                    Text("✓ Уже в маршруте", style = MenuItemTextStyle, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = { creating = true; viewModel.clearActionError() },
                    enabled = !busy,
                    colors = primaryButtonColors(),
                    shape = AppShapes.Button,
                    modifier = Modifier.fillMaxWidth().height(AppDimens.ButtonHeight)
                ) { Text("+ Добавить маршрут", style = ButtonTextStyle) }
            }
            if (busy) CircularProgressIndicator(color = ButtonColor)
            viewModel.actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}
