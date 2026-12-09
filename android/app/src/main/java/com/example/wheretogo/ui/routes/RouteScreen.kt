package com.example.wheretogo.ui.routes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.RouteCardColor

data class RouteData(
    val title: String,
    val description: String,
    val isSelected: Boolean = false
)

@Composable
fun RouteScreen(
    route: RouteData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (route.isSelected) {
                com.example.wheretogo.ui.theme.RouteCardSelectedColor
            } else {
                RouteCardColor
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = route.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = ButtonColor
            )

            Text(
                text = route.description,
                modifier = Modifier.padding(top = 8.dp),
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                color = ButtonColor,
                lineHeight = 17.sp
            )
        }
    }
}
