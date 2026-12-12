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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wheretogo.data.model.RouteData
import com.example.wheretogo.ui.theme.AppDimens
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.ButtonTextStyle
import com.example.wheretogo.ui.theme.InputFieldShape
import com.example.wheretogo.ui.theme.TextLabelStyle
import com.example.wheretogo.ui.theme.primaryButtonColors

@Composable
fun RouteListScreen(
    viewModel: RoutesViewModel = viewModel(),
    onRouteClick: (RouteData) -> Unit = {},
    onAddRouteClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                viewModel.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = ButtonColor
                )

                viewModel.errorMessage != null -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(viewModel.errorMessage.orEmpty(), color = ButtonColor)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.loadRoutes() },
                        colors = primaryButtonColors(),
                        shape = InputFieldShape
                    ) {
                        Text("Повторить", style = ButtonTextStyle)
                    }
                }

                viewModel.routes.isEmpty() -> Text(
                    text = "У вас пока нет маршрутов",
                    style = TextLabelStyle,
                    modifier = Modifier.align(Alignment.Center).padding(20.dp)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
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

        Button(
            onClick = onAddRouteClick,
            colors = primaryButtonColors(),
            shape = InputFieldShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.ButtonHorizontalPadding)
                .padding(vertical = 12.dp)
                .height(AppDimens.ButtonHeight)
        ) {
            Text(
                text = "+ Создать маршрут",
                style = ButtonTextStyle.copy(fontSize = 16.sp)
            )
        }
    }
}
