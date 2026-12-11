package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRouteScreen(
    routesViewModel: RoutesViewModel,
    onRouteCreated: () -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(false) }
    var selectedPlaceIds by remember { mutableStateOf(setOf<Long>()) }

    LaunchedEffect(Unit) {
        if (routesViewModel.allPlaces.isEmpty()) {
            routesViewModel.loadAllPlaces()
        }
    }

    val allPlaces = routesViewModel.allPlaces
    val actionError = routesViewModel.actionError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(20.dp)
    ) {
        Text(
            text = "Создание маршрута",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ButtonColor
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название маршрута") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Публичный маршрут", color = ButtonColor, fontSize = 16.sp)
            Switch(
                checked = isPublic,
                onCheckedChange = { isPublic = it }
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Выберите достопримечательности (${selectedPlaceIds.size} выбрано):",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = ButtonColor
        )

        Spacer(Modifier.height(8.dp))

        if (actionError != null) {
            Text(
                text = actionError,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allPlaces, key = { it.id }) { place ->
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
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFD1E7DD) else Color.White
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
                            fontSize = 14.sp,
                            color = ButtonColor,
                            modifier = Modifier.weight(1f)
                        )
                        Checkbox(
                            checked = isSelected,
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
                        isPublic = isPublic,
                        placeIds = selectedPlaceIds.toList(),
                        onSuccess = onRouteCreated
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = name.isNotBlank()
        ) {
            Text("Создать")
        }
    }
}
