package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.wheretogo.ui.theme.BackgroundColor

// Список сохраненных маршрутов
private val routes = listOf(

    RouteData(
        title = "Маршрут 1",
        description = "Дворцовая площадь → Спас на Крови → Казанский собор",
    ),

    RouteData(
        title = "Маршрут 2",
        description = "Медный всадник → Исаакиевский собор → Александровский сад → Адмиралтейство → Дворцовая площадь",
    ),

    RouteData(
        title = "Маршрут 3",
        description = "Новая Голландия → Мариинский театр → Николо-Богоявленский Морской собор → Семимостье",
    ),

    RouteData(
        title = "Маршрут 4",
        description = "Заячий остров → Петропавловская крепость → Домик Петра I → Крейсер «Аврора»",
    )
)

// Экран со списком маршрутов
@Composable
fun RouteListScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp)
    ) {

        // Список карточек маршрутов
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            items(routes) { route ->

                RouteScreen(
                    route = route
                )
            }
        }
    }
}
