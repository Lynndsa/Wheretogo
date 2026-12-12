package com.example.wheretogo.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Typography as MaterialTypography
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = ButtonColor,
    onPrimary = BackgroundColor,
    primaryContainer = RouteCardColor,
    onPrimaryContainer = ButtonColor,
    secondary = ButtonColor,
    onSecondary = BackgroundColor,
    secondaryContainer = RouteCardSelectedColor,
    onSecondaryContainer = ButtonColor,
    tertiary = ButtonColor,
    onTertiary = BackgroundColor,
    tertiaryContainer = RouteCardColor,
    onTertiaryContainer = ButtonColor,
    background = BackgroundColor,
    onBackground = ButtonColor,
    surface = BackgroundColor,
    onSurface = ButtonColor,
    surfaceVariant = RouteCardColor,
    onSurfaceVariant = ButtonColor,
    surfaceTint = ButtonColor,
    outline = MenuMutedColor,
    outlineVariant = MenuDividerColor,
    inverseSurface = ButtonColor,
    inverseOnSurface = BackgroundColor,
    inversePrimary = RouteCardSelectedColor,
    error = ErrorColor
)

// Пока приложение использует единую светлую палитру.

// Типографика Material 3
val Typography: MaterialTypography = MaterialTypography(
    bodyLarge = ComposeTextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

// Заголовок экрана
val TextHeadStyle = ComposeTextStyle(
    textAlign = TextAlign.Center,
    fontSize = 25.sp,
    color = ButtonColor,
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Bold
)

// Лейблы полей ввода
val TextLabelStyle = ComposeTextStyle(
    fontSize = 17.sp,
    color = ButtonColor,
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Bold
)

// Текст внутри главной кнопки
val ButtonTextStyle = ComposeTextStyle(
    color = BackgroundColor,
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold
)

// Текст ссылок/подсказок снизу
val LinkTextStyle = ComposeTextStyle(
    textAlign = TextAlign.Center,
    fontSize = 15.sp,
    color = ButtonColor,
    textDecoration = TextDecoration.Underline
)


val TextStyle: ComposeTextStyle = ComposeTextStyle(
    textAlign = TextAlign.Justify,
    fontSize = 15.sp,
    color = ButtonColor,

    )
object AppShapes {
    val Avatar = CircleShape
    val Button = RoundedCornerShape(50.dp)
    val InputField = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(16.dp)
    val MenuItem = RoundedCornerShape(12.dp)
    val BottomSheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

// Старое скругление сохраняем для существующих экранов.
val InputFieldShape = AppShapes.Button

object AppElevation {
    val Card = 4.dp
    val CompactCard = 2.dp
    val MenuItem = 0.dp
}

val MenuTitleStyle = TextHeadStyle.copy(fontSize = 24.sp, fontStyle = FontStyle.Normal, textAlign = TextAlign.Start)
// Заголовок верхней панели: обычный регистр, выравнивание слева.
val TopBarTitleStyle = TextHeadStyle.copy(
    fontSize = 18.sp,
    lineHeight = 22.sp,
    fontStyle = FontStyle.Normal,
    fontWeight = FontWeight.SemiBold,
    textAlign = TextAlign.Start
)
val MenuItemTextStyle = TextStyle.copy(textAlign = TextAlign.Start, fontSize = 16.sp)
val MenuSectionTextStyle = MenuItemTextStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MenuMutedColor)

object AppDimens {
    val WelcomeLogoSize = 350.dp
    val WelcomeSpacing = 24.dp
    // Размеры экранов авторизации.
    val AuthPadding = 20.dp
    val AuthSpacing = 16.dp
    val AuthSmallSpacing = 8.dp
    val AuthLogoSize = 76.dp
    val AuthCompactLogoSize = 56.dp
    val AuthIconSize = 32.dp
    val AuthButtonHeight = 52.dp
    val AuthProgressSize = 24.dp

    // Размеры каталога и страницы достопримечательности
    val AttractionPadding = 16.dp
    val AttractionSpacing = 12.dp
    val AttractionSmallSpacing = 8.dp
    val AttractionImageHeight = 220.dp
    val AttractionDetailImageHeight = 260.dp
    val AttractionSwipePadding = 24.dp

    val ScreenPaddingTop: Dp = 20.dp
    val ScreenPaddingHorizontal: Dp = 5.dp

    val TitleBottomSpacer: Dp = 90.dp
    val FieldSpacing: Dp = 16.dp
    val ButtonTopSpacer: Dp = 120.dp
    val LinkTopSpacer: Dp = 10.dp

    val ButtonHeight: Dp = 60.dp
    val ButtonHorizontalPadding: Dp = 30.dp

    const val MenuWidthFraction = 0.78f
    val MenuItemHeight = 48.dp
    val MenuHorizontalPadding = 16.dp
    val MenuItemSpacing = 6.dp
    val MenuIconSize = 24.dp
    val MenuSectionSpacing = 16.dp
    val MenuHeaderHeight = 64.dp
    val MenuTouchSize = 48.dp
    val TopBarHeight = 64.dp
    val TopBarHorizontalPadding = 16.dp
    val TopBarSpacing = 12.dp
    val TopBarIconSize = 24.dp

    // Размеры карточек и списка маршрутов
    val RouteListPadding = 16.dp
    val RouteCardPadding = 16.dp
    val RouteSpacing = 12.dp
    val RouteSmallSpacing = 6.dp
    val RouteIconContainer = 48.dp
    val RouteEmptyIcon = 64.dp

    // Размеры личного кабинета
    val ProfilePadding = 16.dp
    val ProfileCardPadding = 16.dp
    val ProfileAvatarSize = 76.dp
    val ProfileSpacing = 12.dp
    val ProfileButtonHeight = 52.dp
}
// Стилизация полей ввода
@Composable
fun customTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ButtonColor,
    unfocusedBorderColor = ButtonColor,
    cursorColor = ButtonColor,
    focusedTextColor = ButtonColor,
    unfocusedTextColor = ButtonColor,
    focusedLabelColor = ButtonColor,
    unfocusedLabelColor = ButtonColor
)

// Стилизация основной кнопки
@Composable
fun primaryButtonColors() = ButtonDefaults.buttonColors(
    containerColor = ButtonColor,
    contentColor = BackgroundColor
)

val exceptionTypeErrorStyle = ComposeTextStyle(
    color = ErrorColor,
    fontSize = 13.sp,
    fontWeight = FontWeight.Bold,
    fontStyle = FontStyle.Italic
)


@Composable
fun customCheckboxColors() = CheckboxDefaults.colors(
    checkedColor = ButtonColor,
    uncheckedColor = ButtonColor,
    checkmarkColor = BackgroundColor
)

@Composable
fun customSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = BackgroundColor,
    checkedTrackColor = ButtonColor,
    uncheckedTrackColor = RouteCardColor,
    uncheckedThumbColor = ButtonColor,
    uncheckedBorderColor = ButtonColor
)

@Composable
fun WhereToGoTheme(
    darkTheme: Boolean = false,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Типографика личного кабинета
val ProfileNameStyle = MenuTitleStyle.copy(fontSize = 22.sp)
val ProfileSectionStyle = MenuItemTextStyle.copy(fontWeight = FontWeight.Bold)
val ProfileLabelStyle = MenuItemTextStyle.copy(fontSize = 14.sp)
val ProfileMutedStyle = ProfileLabelStyle.copy(color = MenuMutedColor)
val ProfileButtonStyle = ButtonTextStyle.copy(fontSize = 16.sp)
val ProfileLogoutStyle = ProfileSectionStyle.copy(color = ErrorColor)

// Типографика списка маршрутов
val RouteTitleStyle = MenuItemTextStyle.copy(fontWeight = FontWeight.SemiBold)
val RouteDescriptionStyle = MenuItemTextStyle.copy(fontSize = 14.sp, lineHeight = 20.sp)
val RouteMetaStyle = RouteDescriptionStyle.copy(color = MenuMutedColor, fontSize = 13.sp)
val RouteEmptyTitleStyle = RouteTitleStyle.copy(textAlign = TextAlign.Center)
val RouteEmptyTextStyle = RouteDescriptionStyle.copy(textAlign = TextAlign.Center)

// Типографика достопримечательностей
val AttractionTitleStyle = RouteTitleStyle.copy(fontSize = 18.sp)
val AttractionDetailTitleStyle = AttractionTitleStyle.copy(fontSize = 24.sp)
val AttractionBodyStyle = RouteDescriptionStyle.copy(fontSize = 16.sp, lineHeight = 24.sp)
val AttractionMetaStyle = RouteMetaStyle
val AttractionSectionStyle = RouteTitleStyle
val AttractionActionStyle = ProfileButtonStyle

// Общая типографика входа и регистрации.
val AuthBrandStyle = MenuTitleStyle.copy(fontSize = 28.sp, textAlign = TextAlign.Center)
val AuthTitleStyle = MenuTitleStyle.copy(fontSize = 22.sp)
val AuthSubtitleStyle = ProfileMutedStyle.copy(textAlign = TextAlign.Center)
val AuthFieldStyle = ProfileLabelStyle
val AuthLinkStyle = ProfileSectionStyle.copy(textAlign = TextAlign.Center)
val AuthErrorStyle = exceptionTypeErrorStyle.copy(fontStyle = FontStyle.Normal, fontWeight = FontWeight.Normal)

// Стартовый экран, заголовки маршрутов и подписи плеера.
val WelcomeCaptionStyle = TextHeadStyle.copy(
    fontSize = 20.sp, lineHeight = 26.sp, textAlign = TextAlign.Center
)
val RouteHeadingStyle = RouteTitleStyle.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
val RouteStopStyle = RouteDescriptionStyle.copy(fontWeight = FontWeight.SemiBold)
val RouteCaptionStyle = RouteMetaStyle.copy(fontSize = 12.sp, lineHeight = 16.sp)
val PhotoFallbackStyle = RouteCaptionStyle.copy(fontSize = 10.sp, lineHeight = 12.sp)
val AudioTitleStyle = AttractionTitleStyle.copy(fontWeight = FontWeight.Bold)
