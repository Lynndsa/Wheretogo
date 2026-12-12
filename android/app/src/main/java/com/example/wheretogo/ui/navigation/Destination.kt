package com.example.wheretogo.ui.navigation

// Единый список маршрутов навигации приложения.
sealed class Destination(val route: String) {
    data object Login : Destination(LOGIN_ROUTE)
    data object Registration : Destination(REGISTRATION_ROUTE)
    data object Main : Destination(MAIN_ROUTE)
    data object Map : Destination(MAP_ROUTE)
    data object Profile : Destination(PROFILE_ROUTE)
    data object Places : Destination(PLACES_ROUTE)

    // Карточка достопримечательности: маршрут формируется из координат.
    data object AttractionDetails : Destination(ATTRACTION_DETAILS_ROUTE) {
        fun createRoute(lat: Double, lon: Double) =
            "route_attraction_details/$lat/$lon"
    }

    data object Wishlist : Destination(WISHLIST_ROUTE)
    data object MyRoutes : Destination(MY_ROUTES_ROUTE)
    data object ReadyRoutes : Destination(READY_ROUTES_ROUTE)
    data object Settings : Destination(SETTINGS_ROUTE)
    data object AddRoute : Destination(ADD_ROUTE_ROUTE)

    // Детали пользовательского маршрута: передаём его идентификатор.
    data object RouteDetails : Destination(ROUTE_DETAILS_ROUTE) {
        fun createRoute(routeId: Int) = "route_details/$routeId"
    }

    // Строковые идентификаторы и шаблоны маршрутов.
    companion object {
        private const val LOGIN_ROUTE = "route_login"
        private const val REGISTRATION_ROUTE = "route_registration"
        private const val MAIN_ROUTE = "route_main"
        private const val MAP_ROUTE = "route_map"
        private const val PROFILE_ROUTE = "route_profile"
        private const val PLACES_ROUTE = "route_places"
        private const val ATTRACTION_DETAILS_ROUTE =
            "route_attraction_details/{lat}/{lon}"
        private const val WISHLIST_ROUTE = "route_wishlist"
        private const val MY_ROUTES_ROUTE = "route_my_routes"
        private const val READY_ROUTES_ROUTE = "route_ready_routes"
        private const val SETTINGS_ROUTE = "route_settings"
        private const val ADD_ROUTE_ROUTE = "route_add_route"
        private const val ROUTE_DETAILS_ROUTE = "route_details/{routeId}"
    }
}
