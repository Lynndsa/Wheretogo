package com.example.wheretogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.rememberNavController
import com.example.wheretogo.ui.navigation.AppNavHost
import com.example.wheretogo.ui.theme.AppDimens
import com.example.wheretogo.ui.theme.AppShapes
import com.example.wheretogo.ui.theme.ButtonTextStyle
import com.example.wheretogo.ui.theme.LinkTextStyle
import com.example.wheretogo.ui.theme.WelcomeCaptionStyle
import com.example.wheretogo.ui.theme.WhereToGoTheme
import com.example.wheretogo.ui.theme.primaryButtonColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_WhereToGo)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkTheme by produceState(false) {
                if (BuildConfig.DEBUG) {
                    value = withContext(Dispatchers.IO) { readDebugTheme() }
                }
            }
            WhereToGoTheme(darkTheme = darkTheme, dynamicColor = darkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        val navController = rememberNavController()
                        AppNavHost(navController = navController)
                    }
                }
            }
        }
    }

    // Local debug configuration. Only the effective theme and failure type are logged.
    private fun readDebugTheme(): Boolean {
        val file = filesDir.resolve("ui-theme.txt")
        val mode = try {
            if (file.exists()) file.readText().trim() else "light"
        } catch (_: java.io.IOException) {
            android.util.Log.w("WTG_CONFIG", "read_error file=ui-theme.txt theme=light")
            return false
        }
        if (mode != "light" && mode != "dark") {
            android.util.Log.w("WTG_CONFIG", "invalid_value file=ui-theme.txt theme=light")
            return false
        }
        if (mode == "dark" && android.os.Build.VERSION.SDK_INT < 31) {
            android.util.Log.w("WTG_CONFIG", "dynamic_color_unavailable theme=light")
            return false
        }
        android.util.Log.i("WTG_CONFIG", "theme=$mode")
        return mode == "dark"
    }
}

@Composable
fun Greeting(onLoginClick: () -> Unit, onGuestClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Фоновое изображение на весь экран
        Image(
            modifier = Modifier.fillMaxSize(),
            contentDescription = null,
            painter = painterResource(id = R.drawable.main_activity),
            contentScale = ContentScale.Crop
        )

        // Прокрутка сохраняет доступ к кнопкам при увеличенном шрифте и в альбомной ориентации.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    top = AppDimens.ScreenPaddingTop,
                    start = AppDimens.ScreenPaddingHorizontal,
                    end = AppDimens.ScreenPaddingHorizontal
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                modifier = Modifier.size(AppDimens.WelcomeLogoSize),
                contentDescription = "Лого WhereToGo",
                painter = painterResource(id = R.drawable.logo)
            )

            Text(
                text = "Экскурсии, достопримечательности и просто интересные места",
                style = WelcomeCaptionStyle,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(AppDimens.WelcomeSpacing))

            Button(
                onClick = { onLoginClick() },
                modifier = Modifier
                    .padding(horizontal = AppDimens.ButtonHorizontalPadding)
                    .fillMaxWidth()
                    .height(AppDimens.ButtonHeight),
                shape = AppShapes.Button,
                colors = primaryButtonColors()
            ) {
                Text(
                    text = "Войти",
                    style = ButtonTextStyle
                )
            }

            Spacer(modifier = Modifier.height(AppDimens.LinkTopSpacer))

            Text(
                text = "Нет аккаунта? Зарегистрироваться",
                style = LinkTextStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onGuestClick
                    )
            )

            Spacer(modifier = Modifier.height(AppDimens.WelcomeSpacing))
        }
    }
}
