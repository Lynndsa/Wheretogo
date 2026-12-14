# Установка «Куда сходить»

Для работы приложения нужны Android 8.0 (API 26) или новее и интернет. По умолчанию клиент подключается к серверу команды на Render.

## 1. Установить приложение из релиза

1. На телефоне откройте [релиз WhereToGo v1.1.0](https://github.com/Lynndsa/Wheretogo/releases/tag/v1.1.0) или [последний выпуск на GitHub](https://github.com/Lynndsa/Wheretogo/releases/latest).
2. Внизу страницы разверните **Assets**. Нажмите на файл с расширением **.apk**. Если видны только **Source code (zip)** и **Source code (tar.gz)**, готовой сборки в этом выпуске нет. Перейдите к разделу 2, чтобы собрать APK на компьютере.
3. Откройте скачанный APK в «Загрузках». Если Android запросит разрешение на установку из этого источника, дайте его только для проверенного файла команды. После установки отключите разрешение.
4. Нажмите «Установить» → «Открыть». В списке приложений ищите **Where to go**. Если Android сообщает о конфликте подписи с установленной версией, запросите совместимое обновление у команды. Удаление прежней версии стирает локальные данные.
5. Перейдите к [руководству по первой прогулке](usage.md).

## 2. Собрать Android-клиент

Понадобятся Git, Android Studio с поддержкой SDK 37, Android SDK Platform 37, Platform-Tools и JDK 21 для Gradle Daemon. Версии Gradle задаёт Wrapper проекта. Примеры команд рассчитаны на PowerShell в Windows.

1. Получите исходники и перейдите в каталог проекта.

   ```powershell
   git clone https://github.com/Lynndsa/Wheretogo.git
   Set-Location Wheretogo
   ```

2. В Android Studio выберите **File → Open** и откройте именно `Wheretogo/android`. Через SDK Manager установите платформу API 37. Дождитесь синхронизации.
3. Получите ключи [MapTiler](https://cloud.maptiler.com/) для оформления карты и [openrouteservice](https://openrouteservice.org/) для пешеходных маршрутов. Добавьте строки в `android/local.properties`, сохранив существующую строку `sdk.dir`. Замените примеры своими значениями без кавычек.

   ```properties
   MAPTILER_API_KEY=replace_with_maptiler_key
   ORS_API_KEY=replace_with_ors_key
   ```

   Не добавляйте этот файл в Git. Ключи попадают в BuildConfig и могут быть извлечены из APK. Для демонстрации используйте отдельные ключи с ограниченными квотами. С пустыми ключами сборка возможна, но карта или построение пути могут не работать.

4. Синхронизируйте Gradle. В Device Manager создайте эмулятор с API 26 или выше либо подключите телефон с включённой отладкой по USB. Выберите модуль **app**, устройство и **Run**.
5. Чтобы получить отдельный APK, выполните из корня репозитория следующие команды.

   ```powershell
   Set-Location android
   .\gradlew.bat assembleDebug
   Get-Item .\app\build\outputs\apk\debug\app-debug.apk
   Set-Location ..
   ```

   Для установки через ADB при наличии Platform-Tools в PATH выполните из корня `adb install -r android/app/build/outputs/apk/debug/app-debug.apk`. Отладочную сборку используйте для проверки проекта.

## 3. Проверить подключение

В `android/app/src/main/java/com/example/wheretogo/data/remote/RetrofitClient.kt` задан адрес `https://wheretogo-00tp.onrender.com/`. Проверьте доступность каталога из PowerShell.

```powershell
Invoke-RestMethod 'https://wheretogo-00tp.onrender.com/api/v1/custom-places' |
    Select-Object -First 1
```

Ожидается ответ JSON. Пустой список означает, что сервер ответил, но мест для демонстрации нет. Если запрос завершился ошибкой, проверьте сеть и состояние сервера у команды. После входа проверьте отдельно список мест, подложку карты и маршрут между двумя точками. Они используют разные источники данных.

## 4. Запустить собственный сервер при необходимости

Сначала [разверните отдельную учебную базу wtg_demo](database.md) и загрузите демонстрационные точки. Hibernate не создаёт таблицы автоматически. Если используете подготовленную базу команды, пропустите импорт и уточните адрес у ответственного.

1. Установите JDK 25 для Gradle Daemon модуля backend и JDK 21 для Java toolchain. Из корня перейдите в `backend`.
2. Для отдельной учебной базы задайте параметры в текущей сессии PowerShell. Замените адрес и имя базы, используйте выделенную учётную запись. Не запускайте тесты на общей базе команды.

   ```powershell
   Set-Location backend
   $db = Get-Credential -Message 'Учётная запись учебной БД'
   $env:SPRING_DATASOURCE_MYSQL_JDBCURL = 'jdbc:mysql://localhost:3306/wtg_demo'
   $env:SPRING_DATASOURCE_MYSQL_USERNAME = $db.UserName
   $env:SPRING_DATASOURCE_MYSQL_PASSWORD = $db.GetNetworkCredential().Password
   try {
       .\gradlew.bat bootRun
   } finally {
       Remove-Item Env:SPRING_DATASOURCE_MYSQL_PASSWORD
   }
   ```

3. Оставьте сервер запущенным. Во втором окне выполните `Invoke-RestMethod http://localhost:8080/api/v1/custom-places`. Для проверки раздачи аудио откройте `http://localhost:8080/audio/test.mp3`. Сервер ищет записи в `backend/audio` при запуске из `backend`.
4. В `RetrofitClient.kt` измените активную константу `BASE_URL` на `"http://10.0.2.2:8080/"` для стандартного эмулятора Android Studio. Для телефона по USB можно выполнить `adb reverse tcp:8080 tcp:8080` и использовать `"http://127.0.0.1:8080/"`. Сохраните завершающий слеш и пересоберите приложение. Для локальной проверки по HTTP используйте только тестовые данные.
5. Для возврата к серверу команды восстановите исходный HTTPS-адрес и пересоберите клиент. Чтобы остановить локальный сервер, нажмите Ctrl+C.

[Как пользоваться приложением](usage.md) · [Состояние документации](documentation-audit.md)
