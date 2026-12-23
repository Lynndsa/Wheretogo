# Данные и демонстрационная база

## Доступ к базе данных

Основная база проекта размещена в TiDB Cloud. Для подключения запросите у разработчиков проекта JDBC-адрес, имя пользователя и пароль. Передайте их серверу через [переменные окружения](installation.md#локальный-сервер). Не добавляйте эти значения в репозиторий.

Для разработки и тестирования можно развернуть отдельную базу MySQL 8 без доступа к основной базе. Сервер работает с MySQL через Spring Data JPA. Автоматическое создание схемы Hibernate отключено, поэтому для новой базы нужно выполнить SQL-скрипты ниже. Применяйте их только к пустой локальной базе.

## Подготовка

Из корня проекта откройте консоль MySQL командой `mysql -u root -p`. Используйте свободное имя базы. Если имя занято, остановитесь и выберите другое во всех настройках.

```sql
CREATE DATABASE wtg_demo CHARACTER SET utf8mb4;
USE wtg_demo;
SOURCE docs/sql/01-schema.sql
SOURCE docs/sql/02-demo.sql
SOURCE docs/sql/03-refresh-tokens.sql
SELECT id_custom_place, name FROM custom_places ORDER BY id_custom_place;
SELECT id_route, id_custom_place, position FROM route_places ORDER BY id_route, position;
```

[Схему](sql/01-schema.sql) и [демонстрационные данные](sql/02-demo.sql) применяют по одному разу. Будут созданы «Учебная точка А» и «Учебная точка Б» с ID 1 и 2, а также публичная «Пробная прогулка». Войти как DemoCatalog нельзя. Зарегистрируйте отдельную учётную запись.

## Серверные сессии

После основной схемы выполните [03-refresh-tokens.sql](sql/03-refresh-tokens.sql). Без этих таблиц создание сессии при регистрации или входе завершится ошибкой. Для существующей базы согласуйте добавление таблиц с её владельцем; повторно применять базовую схему и демоданные не нужно.

| Таблица | Поля и назначение |
|---|---|
| `refresh_sessions` | `session_id` — UUID, `id_user` — владелец, `expires_at` — Unix-время в секундах, `revoked` — признак отзыва |
| `refresh_tokens` | `token_hash` — SHA-256 в hex (64 символа), `session_id` — ссылка на сессию, `used` — признак использования при ротации |

Открытые refresh-токены и access-токены сервер в этих таблицах не хранит. Использованные хеши сохраняются для обработки повторного использования. Срок сессии фиксируется при входе или регистрации и не продлевается при обновлении.

## Связи

```mermaid
erDiagram
    users ||--o{ refresh_sessions : authenticates
    refresh_sessions ||--o{ refresh_tokens : rotates
    users ||--o| user_information : profile
    users ||--o{ routes : creates
    users ||--o{ favorites : saves
    custom_places ||--o{ favorites : appears_in
    routes ||--o{ route_places : contains
    custom_places ||--o{ route_places : included_in
    users ||--o{ completed_routes : marks
    routes ||--o{ completed_routes : completed_by
```

- `users` хранит уникальный логин и хеш пароля. У `user_information` тот же ключ id_user, телефон и почта уникальны.
- `custom_places` хранит координаты, адрес, описание, категорию и ссылки на медиа. Для встроенной озвучки важен [числовой ID](media.md).
- `routes.is_public` определяет видимость прогулки в общей подборке. Состав хранится в `route_places`, порядок задаёт position. Пара маршрута и места уникальна.
- `favorites` связывает пользователя с местом, `completed_routes` — с маршрутом и временем completed_at. Повтор одной пары исключён составным ключом.

В учебной схеме удаление маршрута каскадно убирает его точки связи и отметки прохождения. Записи каталога сохраняются. [Первоначальная ER-диаграмма](images/er-original.png) оставлена для истории проектирования.
