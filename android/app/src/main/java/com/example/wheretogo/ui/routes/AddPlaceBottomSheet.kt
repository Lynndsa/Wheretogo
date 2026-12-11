package com.example.wheretogo.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.ui.attractions.AttractionSearchField
import com.example.wheretogo.ui.attractions.rememberAttractionImageLoader
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaceBottomSheet(availablePlaces: List<PlaceItem>, actionError: String?, onAddPlace: (PlaceItem) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val imageLoader = rememberAttractionImageLoader()
    val filtered = remember(availablePlaces, query) {
        availablePlaces.filter { query.isBlank() || it.name.orEmpty().contains(query.trim(), true) || it.address.orEmpty().contains(query.trim(), true) }.distinctBy { it.id }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = BackgroundColor) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(horizontal = 20.dp).imePadding()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Добавить место", Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ButtonColor)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Закрыть", tint = ButtonColor) }
            }
            AttractionSearchField(query, { query = it })
            Spacer(Modifier.height(12.dp))
            Text("Доступные места · ${filtered.size}", color = ButtonColor, fontSize = 14.sp)
            if (actionError != null) Text(actionError, color = Color.Red, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(if (query.isNotBlank()) "Ничего не найдено" else "Нет доступных мест", color = ButtonColor)
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(filtered, key = { it.id }) { place ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SubcomposeAsyncImage(model = place.imageUrl, imageLoader = imageLoader, contentDescription = null, contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(BackgroundColor),
                                    loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(20.dp), color = ButtonColor, strokeWidth = 2.dp) } },
                                    error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Нет фото", fontSize = 10.sp, color = ButtonColor) } })
                                Column(Modifier.weight(1f)) {
                                    Text(place.name ?: "Место #${place.id}", color = ButtonColor, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    if (!place.address.isNullOrBlank()) Text(place.address.orEmpty(), color = ButtonColor.copy(alpha = 0.65f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                FilledIconButton(onClick = { onAddPlace(place) }, colors = IconButtonDefaults.filledIconButtonColors(containerColor = ButtonColor, contentColor = Color.White)) {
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
