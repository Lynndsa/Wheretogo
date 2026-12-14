# Автоматические проверки

[CI Checks](https://github.com/Lynndsa/Wheretogo/blob/2e4d55a/.github/workflows/ci.yml) запускается при push и pull_request для main и master, когда затронуты android/**, backend/** или .github/**. Доступен и ручной запуск workflow_dispatch. Изменение только README, регламента и docs не запускает этот workflow автоматически.

| Проверка | Команда в соответствующей папке | Что смотреть |
|---|---|---|
| Android unit | `./gradlew testDebugUnitTest` | app/build/reports/tests/testDebugUnitTest |
| Android Lint | `./gradlew lintDebug` | app/build/reports |
| Debug APK | `./gradlew assembleDebug` | app/build/outputs/apk/debug |
| Detekt | `./gradlew detekt` | app/build/reports/detekt |
| Сервер | `./gradlew build` | build/reports/tests и build/reports/pmd |

В PowerShell на Windows используйте `.\gradlew.bat`. Перед серверными проверками задайте [локальный источник данных](installation.md). После сборки выполните из корня `pwsh -File .github/scripts/check-pmd-quality-gate.ps1`. Скрипт отдельно проверяет XML PMD и возвращает ошибку при найденных нарушениях.

Workflow также содержит проверку секретов Gitleaks. Настройки [CodeQL](https://github.com/Lynndsa/Wheretogo/blob/2e4d55a/.github/workflows/codeql.yml) вынесены отдельно. Успешная сборка не подтверждает доступность внешних сервисов, корректность голосовых записей и прохождение [ручных сценариев](docs/quality-gate-v1.md).

[Результаты локальной проверки](test-report.md)
