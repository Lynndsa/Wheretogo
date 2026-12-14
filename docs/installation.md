# Установка и локальный запуск

## Телефон

Нужен Android 8.0 (API 26) или новее. В [Releases](https://github.com/Lynndsa/Wheretogo/releases) раскройте Assets выбранной версии. Скачайте APK, если он приложен, и откройте его на устройстве. Архивы Source code содержат исходники. При отсутствии APK соберите приложение по инструкции ниже.

## Android-клиент

Клонируйте весь репозиторий. Gradle копирует аудиозаписи из соседней папки `backend/audio`. В Android Studio откройте каталог `android`, установите Android SDK Platform 37 и выберите JDK 21. Для первой синхронизации нужны сеть и доступ к репозиториям зависимостей.

Сохраните строку `sdk.dir`, которую создала IDE, и добавьте в `android/local.properties` собственные значения без кавычек.

```properties
MAPTILER_API_KEY=ваш_ключ_карты
ORS_API_KEY=ваш_ключ_маршрутизации
```

Без ключей Gradle подставляет пустые строки. Для загрузки стиля и региона нужен MapTiler, для пешеходных путей и оптимизации — OpenRouteService. После изменения ключей пересоберите приложение. Эти значения попадают в BuildConfig.

В PowerShell из корня репозитория выполните

```powershell
Set-Location android
.\gradlew.bat testDebugUnitTest assembleDebug
```

Установите `android/app/build/outputs/apk/debug/app-debug.apk` или нажмите Run в IDE. По умолчанию `RetrofitClient.BASE_URL` указывает на `https://wheretogo-00tp.onrender.com/`. Свой сервер для этого варианта запускать не требуется.

## Локальный сервер

В отдельном терминале откройте корень проекта. Для локальной сборки используйте MySQL 8 и JDK 21. Серверный Wrapper использует Gradle 8.7. В CI для backend также выбрана Java 21.

1. Создайте [отдельную базу и демоданные](database.md). Предоставьте локальному пользователю права на эту базу.
2. Задайте все три переменные в том же окне PowerShell, где запускаете сервер. Без переопределения проект использует настройки удалённой базы из `application.properties`.

```powershell
Set-Location backend
$env:SPRING_DATASOURCE_MYSQL_JDBCURL='jdbc:mysql://127.0.0.1:3306/wtg_demo'
$env:SPRING_DATASOURCE_MYSQL_USERNAME='wtg_local'
$env:SPRING_DATASOURCE_MYSQL_PASSWORD=Read-Host 'Пароль MySQL' -MaskInput
.\gradlew.bat bootRun
```

Пример рассчитан на PowerShell 7. Запускайте из `backend`, чтобы относительный путь `audio` указывал на записи проекта. Из другого окна проверьте [каталог](http://127.0.0.1:8080/api/v1/custom-places) и [готовые маршруты](http://127.0.0.1:8080/api/routes/public). Ожидаются две учебные точки и «Пробная прогулка».

Для Android Emulator замените BASE_URL в `RetrofitClient.kt` на `http://10.0.2.2:8080/` и пересоберите клиент. На физическом устройстве с USB-отладкой выполните `adb reverse tcp:8080 tcp:8080` и используйте `http://127.0.0.1:8080/`. Завершающий слеш обязателен. Для локальных опытов используйте вымышленные данные. Перед публикацией верните HTTPS.

[Проверка API](api.md) · [Что учитывать при проверке звука](media.md)
