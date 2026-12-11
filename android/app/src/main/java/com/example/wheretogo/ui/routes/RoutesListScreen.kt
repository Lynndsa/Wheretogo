package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wheretogo.data.model.RouteData
import com.example.wheretogo.ui.theme.BackgroundColor
import androidx.lifecycle.viewmodel.compose.viewModel

// Экран со списком маршрутов
@Composable
fun RouteListScreen(
    viewModel: RoutesViewModel = viewModel(),
    onRouteClick: (RouteData) -> Unit = {},
    onAddRouteClick: () -> Unit = {}
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp)
    ) {
        when {
            viewModel.isLoading ->
                CircularProgressIndicator(Modifier.align(Alignment.Center))

            viewModel.errorMessage != null -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(viewModel.errorMessage.orEmpty())
                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.loadRoutes() }) { Text("Повторить") }
            }

            viewModel.routes.isEmpty() -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("У вас пока нет маршрутов")
                Spacer(Modifier.height(12.dp))
                Button(onClick = onAddRouteClick) { Text("Создать маршрут") }
            }

            else -> Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Button(
                    onClick = onAddRouteClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Создать новый маршрут")
                }
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(viewModel.routes, key = { it.id }) { route ->
                        RouteScreen(
                            route = route,
                            modifier = Modifier.clickable { onRouteClick(route) }
                        )
                    }
                }
            }
        }
    }
}
