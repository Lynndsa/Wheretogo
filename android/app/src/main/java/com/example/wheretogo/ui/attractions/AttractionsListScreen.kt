package com.example.wheretogo.ui.attractions

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor
import okhttp3.OkHttpClient

@Composable
fun AttractionsListScreen(
    onPlaceClick: (PlaceItem) -> Unit = {},
    attractionsViewModel: AttractionsViewModel = viewModel(),
    onlyFavorites: Boolean = false
) {
    val context = LocalContext.current
    val displayedPlaces by
    attractionsViewModel.attractions.collectAsState()

    val isLoading by
    attractionsViewModel.isLoading.collectAsState()

    val errorMessage by
    attractionsViewModel.errorMessage.collectAsState()
    val imageLoader = remember {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(
                        "User-Agent",
                        "WhereToGo/1.0 (Android; image loading)"
                    )
                    .build()

                chain.proceed(request)
            }
            .build()

        ImageLoader.Builder(context)
            .okHttpClient(okHttpClient)
            .build()
    }

    val searchQuery = attractionsViewModel.searchQuery


    // Фильтрация мест по поиску и по избранному
    val filteredPlaces = remember(displayedPlaces, searchQuery, onlyFavorites, attractionsViewModel.favoriteIds) {
        displayedPlaces.filter { place ->
            val matchesSearch = searchQuery.isBlank() || (place.name?.contains(searchQuery, ignoreCase = true) == true)
            val matchesFavorites = !onlyFavorites || attractionsViewModel.isFavorite(place)
            matchesSearch && matchesFavorites
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {

        // Строка поиска + кнопка фильтра избранного
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { attractionsViewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .weight(1f)
                    .height(57.dp),
                placeholder = {
                    Text("Поиск достопримечательности...")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Поиск"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ButtonColor,
                    unfocusedBorderColor = ButtonColor
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {

            isLoading && displayedPlaces.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ButtonColor)
                }
            }

            displayedPlaces.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    errorMessage?.let {
                        Text(
                            text = it,
                            color = Color.Red,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            filteredPlaces.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (onlyFavorites) {
                            "У вас пока нет избранных мест"
                        } else if (searchQuery.isNotBlank()) {
                            "Ничего не найдено"
                        } else {
                            "Поблизости пока нет мест"
                        },
                        color = ButtonColor,
                        fontSize = 16.sp
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredPlaces,
                        key = {
                            "${it.id}_${it.name}_${it.latitude}_${it.longitude}"
                        }
                    ) { place ->

                        if (onlyFavorites) {
                            SwipeToDeleteFavorite(
                                onDelete = {
                                    attractionsViewModel.removeFavoriteFromList(place)
                                }
                            ) {
                                AttractionCard(
                                    place = place,
                                    imageLoader = imageLoader,
                                    onClick = {
                                        onPlaceClick(place)
                                    }
                                )
                            }
                        } else {
                            AttractionCard(
                                place = place,
                                imageLoader = imageLoader,
                                onClick = {
                                    onPlaceClick(place)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttractionCard(
    place: PlaceItem,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundColor)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SubcomposeAsyncImage(
            model = place.imageUrl,
            imageLoader = imageLoader,
            contentDescription = place.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ButtonColor)
                }
            },
            error = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Изображение недоступно",
                        color = ButtonColor
                    )
                }
            },
            onError = { state ->
                Log.e(
                    "IMAGE_ERROR",
                    "Не удалось загрузить: ${place.imageUrl}",
                    state.result.throwable
                )
            }
        )

        place.name?.takeIf { it.isNotBlank() }?.let { name ->
            Text(
                text = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ButtonColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteFavorite(
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFE53935))
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить из избранного",
                    tint = Color.White
                )
            }
        },
        content = {
            content()
        }
    )
}