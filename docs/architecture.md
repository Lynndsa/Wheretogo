# Как устроено приложение

Проект собирается двумя независимыми Gradle Wrapper. Android-клиент написан на Kotlin и Jetpack Compose, сервер — на Java и Spring Boot 3.2.5. Общий ресурс при сборке — записи из backend/audio.

```mermaid
flowchart LR
    UI[Compose] --> VM[ViewModel]
    UI --> Map[MapLibre]
    Map --> Tiles[MapTiler]
    VM --> Api[Retrofit / ApiService]
    Api --> Web[Spring MVC]
    Web --> Service[Сервисы]
    Service --> JPA[Spring Data JPA]
    JPA --> DB[(MySQL / TiDB)]
    VM --> Routing[RoutingRepository]
    Routing --> ORS[OpenRouteService]
    Routing --> Opt[RouteOptimizer]
    UI --> Audio[MP3 и Android TTS]
```

## От входа до карточки

`SessionManager` хранит в Preferences DataStore флаг входа, ID и логин. `AppNavHost` выбирает стартовый экран. Вход и регистрация возвращают ID и логин. [Ограничения авторизации](test-and-security.md) существенны для любых операций с персональными данными.

`RetrofitClient` создаёт клиент основного API. Каталог связывается с избранным и остановками по ID. В переходе к отдельной карточке используются координаты. `OfflineMapManager` загружает регион «СПб и пригороды». Кэш карты не заменяет запросы каталога и маршрутов.

## От списка остановок до линии пути

1. Сервер отдаёт ID мест и позиции. `RouteDetailScreen` сопоставляет их с каталогом. При наличии координат всех мест и хотя бы двух точек запрашивается пешеходная геометрия.
2. `RoutingClient` обращается напрямую к `https://api.heigit.org/openrouteservice/`. В запросах долгота предшествует широте. Для пути используется `v2/directions/foot-walking/geojson`, для матрицы расстояний — `v2/matrix/foot-walking`.
3. Для личной прогулки из 3–50 точек `RouteOptimizer` фиксирует старт и ищет путь без возврата. До 12 точек включительно используется динамическое программирование. Для большего числа точек применяются жадный выбор и улучшение порядка разворотом участков. Глобальный минимум здесь не гарантирован.
4. `RoutesViewModel` сравнивает длины исходного и нового пути через Directions. Перед записью проверяет пользователя и исходный порядок. Только более короткий вариант отправляется в [API перестановки](api.md).

## Звук

При сборке задача GuideAssets копирует MP3 в assets/guides. В карточке работает AudioGuidePlayer, в маршруте — RouteAudioGuide с последовательностью из AudioGuideTextBuilder. [Источники и приоритеты](media.md) различаются для этих экранов.
