# База данных WhereToGo

Схема ниже воспроизводит семь таблиц, используемых JPA в версии `e1f3e38`. Она проверена на локальной MySQL 8.0.44. Это модель для нового учебного стенда. Содержимое и ограничения облачной базы не исследовались.

## Актуальная ER-диаграмма

```mermaid
erDiagram
    users ||--o| user_information : "профиль"
    users ||--o{ routes : "создаёт"
    users ||--o{ favorites : "сохраняет"
    custom_places ||--o{ favorites : "место"
    routes ||--o{ route_places : "остановки"
    custom_places ||--o{ route_places : "входит"
    users ||--o{ completed_routes : "проходит"
    routes ||--o{ completed_routes : "завершён"
    users {
        BIGINT id_user PK
        VARCHAR login UK
        VARCHAR password
    }
    user_information {
        BIGINT id_user PK, FK
        VARCHAR name
        VARCHAR lastname
        VARCHAR surname
        VARCHAR phonenumber UK
        VARCHAR email UK
    }
    custom_places {
        BIGINT id_custom_place PK
        VARCHAR name
        TEXT description
        VARCHAR address
        DOUBLE latitude
        DOUBLE longitude
        VARCHAR category
        VARCHAR image_url
        VARCHAR website_url
        VARCHAR wikipedia_url
        VARCHAR audio_url
    }
    routes {
        INT id_route PK
        BIGINT id_user FK
        VARCHAR name
        BOOLEAN is_public
        TEXT description
    }
    favorites {
        BIGINT id_user PK, FK
        BIGINT id_custom_place PK, FK
    }
    route_places {
        INT id_route PK, FK
        BIGINT id_custom_place PK, FK
        INT position
    }
    completed_routes {
        BIGINT id_user PK, FK
        INT id_route PK, FK
        DATETIME completed_at
    }
```

PK — первичный ключ, FK — внешний ключ, UK — уникальное значение. Два поля PK в одной таблице образуют составной ключ. Например, одну и ту же точку нельзя дважды включить в один маршрут. Позиции начинаются с 1. При перестановке сервер принимает полный список идентификаторов и заново нумерует остановки.

Профиль связан с учётной записью общим идентификатором. При регистрации сервер хеширует пароль через BCrypt. В учебной схеме каскадные связи удаляют зависимые строки. Удаление прогулки удаляет её остановки и отметки завершения, но сохраняет карточки мест. Каскады и индекс по порядку точек выбраны для нового стенда.

## Развёртывание с нуля

1. Установите и запустите MySQL 8.0. Откройте терминал в корне проекта. Запустите клиент `mysql --default-character-set=utf8mb4 -u root -p` или используйте свою учётную запись с правом создания базы. Пароль введите по запросу.
2. Выполните в клиенте MySQL следующие команды. В MySQL Workbench после `USE` откройте SQL-файлы по очереди через File → Open SQL Script и выполните их вместо команд `SOURCE`.

```sql
CREATE DATABASE wtg_demo CHARACTER SET utf8mb4;
USE wtg_demo;
SOURCE docs/sql/01-schema.sql
SOURCE docs/sql/02-demo.sql
SHOW TABLES;
```

3. Если база уже существует, остановитесь и выберите новое имя. Скрипты рассчитаны на один запуск в пустой базе. [01-schema.sql](sql/01-schema.sql) создаёт таблицы, [02-demo.sql](sql/02-demo.sql) добавляет две синтетические точки и публичную «Пробную прогулку». В результате запроса ожидаются позиции 1 и 2. Только у точки А задан `/audio/test.mp3`.
4. Предоставьте отдельной локальной учётной записи приложения права SELECT, INSERT, UPDATE и DELETE только на `wtg_demo.*`. Укажите её при [запуске сервера](installation.md). Демонстрационный автор DemoCatalog нужен для владения маршрутом. Для входа зарегистрируйте нового пользователя.
5. Проверьте `GET /api/v1/custom-places` и `GET /api/routes/public`. Для повторной проверки создайте другую пустую базу. Не импортируйте скрипты в общую БД.

## Исходный макет

![Исходная схема команды из MySQL Workbench](images/er-original.png)

В раннем макете аудио относится к `attractions`, а связь маршрута с объектом хранится в `route_attractions`. В серверном коде карточка и аудио объединены в `custom_places`, а остановки хранятся в `route_places`. Таблица `completed_routes` хранит прохождения. В ней нет признака избранного маршрута. Таблицы `favorite_routes` и `user_settings` в текущих JPA-сущностях не обнаружены. При переходе со старой базы понадобится отдельная миграция с сопоставлением идентификаторов.

[Архитектура](architecture.md) · [API](api.md) · [Проверки](test-report.md)
