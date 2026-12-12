package com.example.wheretogo.ui.attractions

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import okhttp3.OkHttpClient

/** Один загрузчик позволяет карточкам повторно использовать кеш изображений. */
private object AttractionImages {
    private var loader: ImageLoader? = null
    @Synchronized fun get(context: Context): ImageLoader = loader ?: ImageLoader.Builder(context.applicationContext)
        .okHttpClient(OkHttpClient.Builder().addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder()
                .header("User-Agent", "WhereToGo/1.0 (Android; image loading)").build())
        }.build()).build().also { loader = it }
}

@Composable
fun rememberAttractionImageLoader(): ImageLoader {
    val context = LocalContext.current.applicationContext
    return remember(context) { AttractionImages.get(context) }
}
