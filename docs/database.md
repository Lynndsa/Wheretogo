# Данные и демонстрационная база

Backend работает с MySQL через Spring Data JPA. В конфигурации проекта указан TiDB Cloud. Обе настройки автоматического создания схемы Hibernate отключены. Учебная схема в репозитории предназначена для новой локальной базы.

## Подготовка

Из корня проекта откройте консоль MySQL командой `mysql -u root -p`. Используйте свободное имя базы. Если имя занято, остановитесь и выберите другое во всех настройках.

```sql
CREATE DATABASE wtg_demo CHARACTER SET utf8mb4;
USE wtg_demo;
SOURCE docs/sql/01-schema.sql
SOURCE docs/sql/02-demo.sql
SELECT id_custom_place, name FROM custom_places ORDER BY id_custom_place;
SELECT id_route, id_custom_place, position FROM route_places ORDER BY id_route, position;
```

[Схему](sql/01-schema.sql) и [демонстрационные данные](sql/02-demo.sql) применяют по одному разу. Будут созданы «Учебная точка А» и «Учебная точка Б» с ID 1 и 2, а также публичная «Пробная прогулка». Войти как DemoCatalog нельзя. Зарегистрируйте отдельную учётную запись.

## Связи

```mermaid
erDiagram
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
