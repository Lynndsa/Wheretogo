package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wheretogo.ui.attractions.AttractionSearchField
import com.example.wheretogo.ui.theme.*

/** Поиск меняет видимый список, сохраняя выбор мест для нового маршрута. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRouteScreen(
    routesViewModel: RoutesViewModel,
    onRouteCreated: () -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlaceIds by remember { mutableStateOf(setOf<Long>()) }

    LaunchedEffect(Unit) {
        if (routesViewModel.allPlaces.isEmpty()) {
            routesViewModel.loadAllPlaces()
        }
    }

    val allPlaces = routesViewModel.allPlaces
    val filteredPlaces = remember(allPlaces, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) allPlaces else allPlaces.filter { place ->
            place.name.orEmpty().contains(query, ignoreCase = true)
        }
    }
    val fieldColors = customTextFieldColors()
    val actionError = routesViewModel.actionError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(20.dp)
    ) {
        Text(
            text = "Создание маршрута",
            style = RouteHeadingStyle,
            color = ButtonColor
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(100) },
            supportingText = {
                Text("Не более 100 символов (${name.length}/100)")
            },
            label = { Text("Название маршрута") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = InputFieldShape,
            colors = fieldColors
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание") },
            modifier = Modifier.fillMaxWidth(),
            shape = InputFieldShape,
            colors = fieldColors
        )

        Spacer(Modifier.height(12.dp))

        AttractionSearchField(searchQuery, { searchQuery = it })

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Выберите достопримечательности (${selectedPlaceIds.size} выбрано):",
            style = RouteTitleStyle,
            color = ButtonColor
        )

        Spacer(Modifier.height(8.dp))

        if (actionError != null) {
            Text(
                text = actionError,
                color = ErrorColor,
                style = RouteDescriptionStyle,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filteredPlaces.isEmpty() && searchQuery.isNotBlank()) {
                item {
                    Text(
                        text = "Ничего не найдено",
                        color = ButtonColor,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
            items(filteredPlaces, key = { it.id }) { place ->
                val isSelected = place.id in selectedPlaceIds
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedPlaceIds = if (isSelected) {
                                selectedPlaceIds - place.id
                            } else {
                                selectedPlaceIds + place.id
                            }
                        },
                    shape = AppShapes.Card,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) RouteCardSelectedColor else SurfaceColor
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = place.name ?: "Место #${place.id}",
                            style = RouteDescriptionStyle,
                            color = ButtonColor,
                            modifier = Modifier.weight(1f)
                        )
                        Checkbox(
                            checked = isSelected,
                            colors = customCheckboxColors(),
                            onCheckedChange = { checked ->
                                selectedPlaceIds = if (checked) {
                                    selectedPlaceIds + place.id
                                } else {
                                    selectedPlaceIds - place.id
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (name.isNotBlank()) {
                    routesViewModel.createRoute(
                        name = name,
                        description = description.ifBlank { null },
                        isPublic = false,
                        placeIds = selectedPlaceIds.toList(),
                        onSuccess = onRouteCreated
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(AppDimens.ButtonHeight),
            colors = primaryButtonColors(),
            shape = AppShapes.Button,
            enabled = name.isNotBlank()
        ) {
            Text("Создать маршрут", style = ProfileButtonStyle)
        }
    }
}
