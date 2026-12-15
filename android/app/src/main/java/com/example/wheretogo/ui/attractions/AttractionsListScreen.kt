package com.example.wheretogo.ui.attractions

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.AppDimens
import com.example.wheretogo.ui.theme.AppShapes
import com.example.wheretogo.ui.theme.AppElevation
import com.example.wheretogo.ui.theme.SurfaceColor
import com.example.wheretogo.ui.theme.ErrorColor
import com.example.wheretogo.ui.theme.FavoriteColor
import com.example.wheretogo.ui.theme.FavoriteInactiveColor
import com.example.wheretogo.ui.theme.FavoriteDeleteColor
import com.example.wheretogo.ui.theme.AttractionTitleStyle
import com.example.wheretogo.ui.theme.AttractionMetaStyle
import com.example.wheretogo.ui.theme.AttractionBodyStyle
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun AttractionsListScreen(
    onPlaceClick: (PlaceItem) -> Unit = {},
    attractionsViewModel: AttractionsViewModel = viewModel(),
    onlyFavorites: Boolean = false
) {
    val imageLoader = rememberAttractionImageLoader()

    val searchQuery = attractionsViewModel.searchQuery
    val displayedPlaces by attractionsViewModel.attractions.collectAsState()
    val isLoading by attractionsViewModel.isLoading.collectAsState()
    val errorMessage by attractionsViewModel.errorMessage.collectAsState()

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
            .padding(horizontal = AppDimens.AttractionPadding, vertical = AppDimens.AttractionSmallSpacing)
    ) {

        // Общая строка поиска используется и в избранном.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimens.AttractionSmallSpacing)
        ) {
            AttractionSearchField(
                query = searchQuery,
                onQueryChange = attractionsViewModel::updateSearchQuery,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(AppDimens.AttractionSpacing))

        when {

            isLoading && displayedPlaces.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ButtonColor)
                }
            }

            errorMessage != null && displayedPlaces.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize().pointerInput(attractionsViewModel) {
                        val threshold = 64.dp.toPx()
                        var distance = 0f
                        detectVerticalDragGestures(
                            onDragStart = { distance = 0f },
                            onVerticalDrag = { _, delta -> distance -= delta },
                            onDragEnd = {
                                if (distance >= threshold) attractionsViewModel.retryPlaces()
                            }
                        )
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        AppDimens.AttractionSpacing, Alignment.CenterVertically
                    )
                ) {
                    Text(errorMessage.orEmpty(), color = ErrorColor, textAlign = TextAlign.Center)
                    Text("Проведите вверх, чтобы загрузить места заново",
                        style = AttractionBodyStyle, textAlign = TextAlign.Center)
                    Button(onClick = attractionsViewModel::retryPlaces) {
                        Text("Повторить")
                    }
                }
            }

            filteredPlaces.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "Ничего не найдено"
                        } else if (onlyFavorites) {
                            "У вас пока нет избранных мест"
                        } else {
                            "Пока нет достопримечательностей"
                        },
                        color = ButtonColor,
                        style = AttractionBodyStyle
                    )
                }
            }

            else -> {
                Text("Найдено мест: ${filteredPlaces.size}", style = AttractionMetaStyle)
                Spacer(Modifier.height(AppDimens.AttractionSmallSpacing))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.AttractionSpacing)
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
                                    isFavorite = attractionsViewModel.isFavorite(place),
                                    onFavoriteClick = { attractionsViewModel.toggleFavorite(place) },
                                    onClick = {
                                        onPlaceClick(place)
                                    }
                                )
                            }
                        } else {
                            AttractionCard(
                                place = place,
                                imageLoader = imageLoader,
                                isFavorite = attractionsViewModel.isFavorite(place),
                                onFavoriteClick = { attractionsViewModel.toggleFavorite(place) },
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

// Карточка используется в каталоге и списке избранного.
@Composable
fun AttractionCard(
    place: PlaceItem,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
    isFavorite: Boolean = false,
    onFavoriteClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth().clip(AppShapes.Card).clickable(onClick = onClick),
        shape = AppShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = AppElevation.CompactCard)
    ) {
        SubcomposeAsyncImage(
            model = place.imageUrl,
            imageLoader = imageLoader,
            contentDescription = place.name,
            modifier = Modifier.fillMaxWidth().height(AppDimens.AttractionImageHeight)
                .background(BackgroundColor),
            contentScale = ContentScale.Crop,
            loading = {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ButtonColor)
                }
            },
            error = {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Изображение недоступно", style = AttractionMetaStyle)
                }
            },
            onError = { state ->
                Log.e("IMAGE_ERROR", "Не удалось загрузить фотографию", state.result.throwable)
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppDimens.AttractionPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(place.name.orEmpty().ifBlank { "Без названия" }, style = AttractionTitleStyle)
                if (!place.address.isNullOrBlank()) {
                    Spacer(Modifier.height(AppDimens.AttractionSmallSpacing))
                    Text(place.address.orEmpty(), style = AttractionMetaStyle)
                }
            }
            // Сердечко обрабатывает нажатие отдельно от открытия карточки.
            if (onFavoriteClick != null) {
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Убрать из избранного" else "В избранное",
                        tint = if (isFavorite) FavoriteColor else FavoriteInactiveColor
                    )
                }
            }
        }
    }
}

// Удаление из избранного свайпом справа налево.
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
                    .clip(AppShapes.Card)
                    .background(FavoriteDeleteColor)
                    .padding(end = AppDimens.AttractionSwipePadding),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить из избранного",
                    tint = SurfaceColor
                )
            }
        },
        content = {
            content()
        }
    )
}
