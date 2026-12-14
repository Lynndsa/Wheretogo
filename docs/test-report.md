# Протокол проверки от 14 декабря 2026 года

Исходники master на [2e4d55a](https://github.com/Lynndsa/Wheretogo/commit/2e4d55a164ac1d87855d3ad359a899364eabb1a9). Локальное окружение Windows, Gradle Wrapper, зависимости из кэша. Результаты взяты из XML JUnit.

| Набор | Тестов | Ошибки и пропуски |
|---|---:|---:|
| ApiServiceTest и SendTestRequestTest | 10 | 0 |
| OfflineProgressTest и PlacesLoaderTest | 12 | 0 |
| TourPlaylistTest | 2 | 0 |
| LoginValidatorTest и RegistrationValidatorTest | 28 | 0 |
| ExampleUnitTest | 1 | 0 |
| **Android всего** | **53** | **0** |
| PlaceValidationTest | 2 | 0 |
| RegistrationExceptionHandlerTest | 1 | 0 |
| **Backend, изолированный набор** | **3** | **0** |

Из android выполнялась команда `.\gradlew.bat testDebugUnitTest --offline`. В отдельной копии исходников backend выполнялась команда `.\gradlew.bat test --offline --tests '*PlaceValidationTest' --tests '*RegistrationExceptionHandlerTest'`. Для первого запуска без локального кэша уберите --offline.

Серверный запуск с CustomPlaceServiceTest и контекстом Spring не дал подтверждённого результата. В журнале JVM появилась ошибка attach. Этот запуск не включён в таблицу. Полный CI, устройство, опубликованный сервер, фактическое воспроизведение и интеграция с MySQL в этом протоколе не проверены.

## Как повторить интеграционную проверку

1. Создайте новую [учебную базу](database.md). Запустите [сервер](installation.md) с явным локальным подключением. До теста не регистрируйте пользователя TestWalk.
2. Убедитесь, что на порту 8080 работает именно этот процесс, в каталоге две учебные точки, а /audio/test.mp3 доступен.
3. Из корня выполните `pwsh -File docs/check-api.ps1 -Port 8080 -FreshDemo`. Скрипт проверяет каталог, аудиоресурс, публичную прогулку, регистрацию, вход, профиль, избранное, личный маршрут и прохождение.
4. Ожидаемый итог — OK. Созданный пользователь остаётся в базе. Для повторного прогона подготовьте другую чистую базу.

[Предыдущий протокол](https://github.com/Lynndsa/Wheretogo/blob/2e4d55a/docs/test-report.md) относится к более ранним проверкам.
