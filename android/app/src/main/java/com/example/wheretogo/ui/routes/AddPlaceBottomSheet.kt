package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.ui.attractions.AttractionSearchField
import com.example.wheretogo.ui.attractions.rememberAttractionImageLoader
import com.example.wheretogo.ui.theme.*

/** Показывает доступные места для добавления в уже открытый маршрут. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaceBottomSheet(
    availablePlaces: List<PlaceItem>,
    actionError: String?,
    busy: Boolean,
    onAddPlace: (PlaceItem) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val imageLoader = rememberAttractionImageLoader()
    val filtered = remember(availablePlaces, query) {
        availablePlaces.filter { query.isBlank() || it.name.orEmpty().contains(query.trim(), true) || it.address.orEmpty().contains(query.trim(), true) }.distinctBy { it.id }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = BackgroundColor) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(horizontal = 20.dp).imePadding()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Добавить место", Modifier.weight(1f), style = RouteHeadingStyle, color = ButtonColor)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Закрыть", tint = ButtonColor) }
            }
            AttractionSearchField(query, { query = it })
            Spacer(Modifier.height(12.dp))
            Text("Доступные места · ${filtered.size}", color = ButtonColor, style = RouteDescriptionStyle)
            if (actionError != null) Text(actionError, color = ErrorColor, style = RouteMetaStyle)
            Spacer(Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(if (query.isNotBlank()) "Ничего не найдено" else "Нет доступных мест", color = ButtonColor)
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(filtered, key = { it.id }) { place ->
                        Card(shape = AppShapes.Card, colors = CardDefaults.cardColors(containerColor = SurfaceColor)) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SubcomposeAsyncImage(model = place.imageUrl, imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(64.dp).clip(AppShapes.MenuItem).background(BackgroundColor),
                                    loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(20.dp), color = ButtonColor, strokeWidth = 2.dp) } },
                                    error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Нет фото", style = PhotoFallbackStyle, color = ButtonColor) } })
                                Column(Modifier.weight(1f)) {
                                    Text(place.name ?: "Место #${place.id}", color = ButtonColor, style = RouteStopStyle)
                                    if (!place.address.isNullOrBlank()) Text(place.address.orEmpty(), style = RouteCaptionStyle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                FilledIconButton(
                                    onClick = { onAddPlace(place) },
                                    enabled = !busy,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = ButtonColor,
                                        contentColor = SurfaceColor,
                                        disabledContainerColor = Color(0xFFD9D9D9),
                                        disabledContentColor = Color(0xFF969696)
                                    )
                                ) {
                                    Icon(Icons.Default.Add, "Добавить ${place.name.orEmpty()}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
