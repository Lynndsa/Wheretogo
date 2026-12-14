package com.example.wheretogo.ui.attractions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Box
import coil.compose.SubcomposeAsyncImage
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import com.example.wheretogo.data.model.PlaceItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.example.wheretogo.ui.theme.AppDimens
import com.example.wheretogo.ui.theme.AppShapes
import com.example.wheretogo.ui.theme.AppElevation
import com.example.wheretogo.ui.theme.SurfaceColor
import com.example.wheretogo.ui.theme.ButtonColor
import com.example.wheretogo.ui.theme.FavoriteColor
import com.example.wheretogo.ui.theme.FavoriteInactiveColor
import com.example.wheretogo.ui.theme.AttractionDetailTitleStyle
import com.example.wheretogo.ui.theme.AttractionBodyStyle
import com.example.wheretogo.ui.theme.AttractionMetaStyle
import com.example.wheretogo.ui.theme.AttractionSectionStyle
import com.example.wheretogo.ui.theme.AttractionActionStyle
import com.example.wheretogo.ui.theme.BackgroundColor
import com.example.wheretogo.ui.theme.LinkTextStyle
import com.example.wheretogo.ui.theme.primaryButtonColors

@Composable
fun AttractionScreen(
    attraction: PlaceItem,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    onAddToRouteClick: () -> Unit = {},
    fromRoute: Boolean = false,
) {
    val uriHandler = LocalUriHandler.current
    val imageLoader = rememberAttractionImageLoader()

    Column(Modifier.fillMaxSize().background(BackgroundColor)) {
        // Основная информация прокручивается независимо от нижней панели.
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(AppDimens.AttractionPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.AttractionSpacing)
        ) {
            SubcomposeAsyncImage(
                model = attraction.imageUrl,
                imageLoader = imageLoader,
                contentDescription = attraction.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(AppDimens.AttractionDetailImageHeight)
                    .clip(AppShapes.Card).background(SurfaceColor),
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ButtonColor)
                    }
                },
                error = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Изображение недоступно", style = AttractionMetaStyle)
                    }
                }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    attraction.name.orEmpty().ifBlank { "Без названия" },
                    modifier = Modifier.weight(1f),
                    style = AttractionDetailTitleStyle
                )
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "Убрать из избранного" else "Добавить в избранное",
                        tint = if (isFavorite) FavoriteColor else FavoriteInactiveColor
                    )
                }
            }
            if (!attraction.address.isNullOrBlank()) {
                AttractionInfoCard {
                    Text("Адрес", style = AttractionSectionStyle)
                    Text(attraction.address.orEmpty(), style = AttractionBodyStyle)
                }
            }
            // Не показываем пустые разделы, если сервер не вернул данные.
            if (!attraction.description.isNullOrBlank()) {
                AttractionInfoCard {
                    Text("О достопримечательности", style = AttractionSectionStyle)
                    Text(attraction.description.orEmpty(), style = AttractionBodyStyle)
                }
            }
            if (!attraction.websiteUrl.isNullOrBlank() || !attraction.wikipediaUrl.isNullOrBlank()) {
                AttractionInfoCard {
                    Text("Подробнее", style = AttractionSectionStyle)
                    Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.AttractionPadding)) {
                        attraction.websiteUrl?.takeIf { it.isNotBlank() }?.let { url ->
                            Text("Сайт", style = LinkTextStyle, modifier = Modifier.clickable { uriHandler.openUri(url) })
                        }
                        attraction.wikipediaUrl?.takeIf { it.isNotBlank() }?.let { url ->
                            Text("Википедия", style = LinkTextStyle, modifier = Modifier.clickable { uriHandler.openUri(url) })
                        }
                    }
                }
            }
        }

        // При открытии из маршрута сохраняем аудиогид вместо кнопки добавления.
        if (fromRoute) {
            AudioGuidePlayer(
                placeId = attraction.id,
                audioUrl = attraction.audioUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.AttractionSpacing, vertical = AppDimens.AttractionSmallSpacing)
                    .navigationBarsPadding()
            )
        } else {
            // Кнопка закреплена внизу и не прокручивается
            Button(
                onClick = onAddToRouteClick,
                colors = primaryButtonColors(),
                shape = AppShapes.Button,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.ButtonHorizontalPadding)
                    .padding(top = AppDimens.AttractionSpacing, bottom = AppDimens.AttractionSpacing)
                    .navigationBarsPadding()
                    .height(AppDimens.ButtonHeight)
            ) {
                Text(text = "Добавить в маршрут", style = AttractionActionStyle)
            }
        }
    }
}


// Общая карточка для информационных разделов страницы.
@Composable
private fun AttractionInfoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = AppElevation.CompactCard)
    ) {
        Column(
            modifier = Modifier.padding(AppDimens.AttractionPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.AttractionSmallSpacing)
        ) { content() }
    }
}
