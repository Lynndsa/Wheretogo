package com.example.wheretogo.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.example.wheretogo.data.remote.RetrofitClient
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.wheretogo.Greeting
import com.example.wheretogo.data.local.SessionManager
import com.example.wheretogo.ui.auth.LoginWindow
import com.example.wheretogo.ui.auth.RegistrationWindow
import com.example.wheretogo.ui.attractions.AttractionScreen
import com.example.wheretogo.ui.attractions.AttractionsListScreen
import com.example.wheretogo.ui.attractions.AttractionsViewModel
import com.example.wheretogo.ui.map.MapWindow
import com.example.wheretogo.ui.profile.ProfileScreen
import com.example.wheretogo.ui.routes.AddToRouteBottomSheet
import com.example.wheretogo.ui.routes.CreateRouteScreen
import com.example.wheretogo.ui.routes.RouteDetailScreen
import com.example.wheretogo.ui.routes.ReadyRoutesScreen
import com.example.wheretogo.ui.routes.RouteListScreen
import com.example.wheretogo.ui.routes.RoutesViewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import com.example.wheretogo.data.remote.dto.RefreshTokenRequest
import com.example.wheretogo.data.repository.PlacesRepository

// Шаблон маршрута карточки места, открытой из пользовательского маршрута.
private const val ROUTE_ATTRACTION_DETAILS = "route_attraction/{placeId}"

// Определяем заголовок верхней панели по текущему маршруту.
private fun getScreenTitle(route: String?): String {
    return when {
        route == ROUTE_ATTRACTION_DETAILS -> "Достопримечательность"
        route == Destination.Profile.route -> "Профиль"
        route == Destination.Map.route -> "Карта"
        route == Destination.Places.route || route == Destination.AttractionDetails.route -> "Достопримечательности"
        route == Destination.Wishlist.route -> "Избранное"
        route == Destination.MyRoutes.route -> "Мои маршруты"
        route == Destination.ReadyRoutes.route -> "Готовые маршруты"
        route == Destination.AddRoute.route -> "Добавить маршрут"
        route?.startsWith("route_details/") == true -> "Маршрут"
        else -> ""
    }
}

// Главный контейнер навигации приложения.
@Composable
fun AppNavHost(
    navController: NavHostController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Состояние восстановления токена
    var tokenRestored by remember {
        mutableStateOf(false)
    }

    // Восстанавливаем JWT из сохранённой сессии
    LaunchedEffect(Unit) {

        RetrofitClient.init(context)

        val tokens = SessionManager.readTokens(context)

        if (tokens == null) {
            SessionManager.clearSession(context)
        }

        tokenRestored = true
    }

    // Ожидаем восстановления токена
    if (!tokenRestored) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Общие ViewModel используются несколькими экранами.
    val attractionsViewModel: AttractionsViewModel = viewModel()
    val routeViewModel: RoutesViewModel = viewModel()

    // Первоначальная загрузка всех достопримечательностей
    LaunchedEffect(Unit) {
        PlacesRepository.loadPlaces()
    }

    // Состояние видимости бокового меню.
    var menuOpen by remember {
        mutableStateOf(false)
    }


    // Следим за текущим экраном для заголовка и выделения пункта меню.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val screenTitle = getScreenTitle(currentRoute)

    // На экранах входа и регистрации меню не отображается.
    val showMenuButton = currentRoute != null && currentRoute !in listOf(
        Destination.Main.route,
        Destination.Login.route,
        Destination.Registration.route
    )

    // Получаем состояние сохранённой пользовательской сессии.
    val isLoggedIn by SessionManager
        .isLoggedIn(context)
        .collectAsState(initial = null)

    // Пока состояние сессии неизвестно, показываем индикатор загрузки.
    if (isLoggedIn == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Начальный экран зависит от наличия сохранённой сессии.
    val startDestination = remember {
        if (isLoggedIn == true) {
            Destination.Map.route
        } else {
            Destination.Main.route
        }
    }
    LaunchedEffect(isLoggedIn, currentRoute) {

        val publicScreens = setOf(
            Destination.Main.route,
            Destination.Login.route,
            Destination.Registration.route
        )

        if (isLoggedIn == false &&
            currentRoute != null &&
            currentRoute !in publicScreens
        ) {

            menuOpen = false

            navController.navigate(Destination.Login.route) {
                popUpTo(navController.graph.id) {
                    inclusive = false
                }

                launchSingleTop = true
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (showMenuButton) {
                AppTopBar(
                    title = screenTitle,
                    onMenuClick = {
                        menuOpen = true
                    }
                )
            }

            // Граф навигации: связываем маршруты с экранами.
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.weight(1f)
            ) {
                // Стартовый экран приложения.
                composable(route = Destination.Main.route) {
                    Greeting(
                        onLoginClick = {
                            navController.navigate(Destination.Login.route)
                        },
                        onGuestClick = {
                            navController.navigate(Destination.Registration.route)
                        }
                    )
                }

                // Регистрация и сохранение сессии после успеха.
                composable(route = Destination.Registration.route) {
                    RegistrationWindow(
                        onLoginClick = {
                            navController.navigate(Destination.Login.route)
                        },
                        onRegisterSuccess = { result ->
                            scope.launch {

                                SessionManager.saveSession(context, result)

                                navController.navigate(Destination.Map.route) {
                                    popUpTo(Destination.Main.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                // Авторизация и переход на карту.
                composable(route = Destination.Login.route) {
                    LoginWindow(
                        onRedistrationClick = {
                            navController.navigate(Destination.Registration.route)
                        },
                        onLoginSuccess = { result ->
                            scope.launch {

                                SessionManager.saveSession(context, result)

                                navController.navigate(Destination.Map.route) {
                                    popUpTo(Destination.Main.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                // Профиль пользователя и выход из аккаунта.
                composable(route = Destination.Profile.route) {
                    ProfileScreen(
                        onLogout = {
                            scope.launch {

                                val tokens = SessionManager.readTokens(context)

                                SessionManager.clearSession(context)

                                if (tokens != null) {
                                    launch {
                                        try {
                                            val response = RetrofitClient.authApi.logout(
                                                RefreshTokenRequest(tokens.refresh)
                                            )

                                            response.errorBody()?.close()

                                        } catch (e: kotlinx.coroutines.CancellationException) {
                                            throw e
                                        } catch (e: java.io.IOException) {
                                            // Локальная сессия уже очищена
                                        }
                                    }
                                }
                            }
                        }
                    )
                }

                // Карта: выбор места открывает его карточку.
                composable(route = Destination.Map.route) {
                    MapWindow(
                        onPlaceClick = { place ->
                            attractionsViewModel.selectAttraction(place)

                            val lat = place.latitude
                            val lon = place.longitude

                            if (lat != null && lon != null) {
                                navController.navigate(
                                    Destination.AttractionDetails.createRoute(lat, lon)
                                )
                            }
                        }
                    )
                }

                // Список всех достопримечательностей.
                composable(route = Destination.Places.route) {
                    AttractionsListScreen(
                        attractionsViewModel = attractionsViewModel,
                        onPlaceClick = { place ->
                            attractionsViewModel.selectAttraction(place)

                            val lat = place.latitude
                            val lon = place.longitude

                            if (lat != null && lon != null) {
                                navController.navigate(
                                    Destination.AttractionDetails.createRoute(lat, lon)
                                )
                            }
                        },
                        onlyFavorites = false
                    )
                }

                // Карточка выбранного места и добавление в маршрут.
                composable(route = Destination.AttractionDetails.route) {
                    val attraction = attractionsViewModel.selectedAttraction
                    val isLoading by attractionsViewModel.isLoading.collectAsState()

                    when {
                        attraction != null -> {
                            var showRouteSheet by remember(attraction.id) { mutableStateOf(false) }
                            AttractionScreen(
                                attraction = attraction,
                                isFavorite = attractionsViewModel.isFavorite(attraction),
                                onFavoriteClick = { attractionsViewModel.toggleFavorite(attraction) },
                                onAddToRouteClick = {
                                    routeViewModel.clearActionError()
                                    showRouteSheet = true
                                }
                            )
                            if (showRouteSheet) {
                                AddToRouteBottomSheet(
                                    placeId = attraction.id,
                                    viewModel = routeViewModel,
                                    onDismiss = { showRouteSheet = false }
                                )
                            }
                        }

                        isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        else -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Достопримечательность не найдена")
                            }
                        }
                    }
                }

                //Передаем только избранное
                composable(route = Destination.Wishlist.route) {
                    AttractionsListScreen(
                        attractionsViewModel = attractionsViewModel,
                        onPlaceClick = { place ->
                            attractionsViewModel.selectAttraction(place)

                            val lat = place.latitude
                            val lon = place.longitude

                            if (lat != null && lon != null) {
                                navController.navigate(
                                    Destination.AttractionDetails.createRoute(lat, lon)
                                )
                            }
                        },
                        onlyFavorites = true
                    )
                }
                // Список пользовательских маршрутов.
                composable(route = Destination.MyRoutes.route) {
                    RouteListScreen(
                        viewModel = routeViewModel,
                        onRouteClick = { route ->
                            navController.navigate(Destination.RouteDetails.createRoute(route.id))
                        }
                    )
                }

                composable(route = Destination.ReadyRoutes.route) {
                    ReadyRoutesScreen(routesViewModel = routeViewModel) { placeId ->
                        navController.navigate("route_attraction/$placeId")
                    }
                }


                // Создание маршрута с возвратом на предыдущий экран.
                composable(route = Destination.AddRoute.route) {
                    CreateRouteScreen(
                        routesViewModel = routeViewModel,
                        onRouteCreated = {
                            navController.popBackStack()
                        },
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    // Маршрут принимает идентификатор для открытия деталей.
                    route = Destination.RouteDetails.route,
                    arguments = listOf(navArgument("routeId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val routeId = backStackEntry.arguments?.getInt("routeId") ?: 0
                    RouteDetailScreen(
                        routeId = routeId,
                        routesViewModel = routeViewModel,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onPlaceClick = { placeId ->
                            navController.navigate("route_attraction/$placeId")
                        }
                    )
                }

                composable(
                    // Карточка места из маршрута принимает идентификатор места.
                    route = ROUTE_ATTRACTION_DETAILS,
                    arguments = listOf(navArgument("placeId") { type = NavType.LongType })
                ) { entry ->
                    val placeId = entry.arguments?.getLong("placeId")
                    val attraction = routeViewModel.allPlaces.find { it.id == placeId }

                    if (attraction != null) {
                        AttractionScreen(
                            attraction = attraction,
                            isFavorite = attractionsViewModel.isFavorite(attraction),
                            onFavoriteClick = { attractionsViewModel.toggleFavorite(attraction) },
                            fromRoute = true
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Достопримечательность не найдена")
                        }
                    }
                }
            }
        }

        // Меню рисуется поверх графа навигации и получает текущий маршрут.
        SideMenu(
            visible = menuOpen,
            currentRoute = currentRoute,
            onDismiss = {
                menuOpen = false
            },
            onItemClick = { route ->
                menuOpen = false

                if (route != currentRoute) {
                    navController.navigate(route) {
                        popUpTo(Destination.Map.route)
                        launchSingleTop = true
                    }
                }
            }
        )
    }
}

// Временный экран для ещё не реализованных разделов.
@Composable
private fun Placeholder(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(title)
    }
}
