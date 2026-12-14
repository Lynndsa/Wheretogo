# HTTP API WhereToGo

Базовый адрес локального сервера — `http://127.0.0.1:8080`. Ниже перечислены 22 операции прикладных контроллеров. Тела запросов передаются как JSON. [Сохранённая схема](openapi.json) описывает параметры и успешные ответы. Схему запущенного сервера можно получить на [/v3/api-docs](http://127.0.0.1:8080/v3/api-docs).

## Учётная запись и каталог

| Метод и путь | Входные данные | Успех |
|---|---|---|
| POST /api/auth/register | name, phonenumber, email, password, confirmPassword | 201, idUser и login |
| POST /api/auth/login | login, password | 200, idUser и login |
| GET /api/profile/{idUser} | ID в пути | 200, профиль |
| PUT /api/profile/{idUser} | login, name, lastname, surname, phonenumber, email | 200, обновлённый профиль |
| GET /api/v1/custom-places | Без параметров | 200, массив мест |
| GET /api/favorites/{userId} | ID в пути | 200, массив ID мест |
| POST /api/favorites/{userId}/{customPlaceId} | Оба ID в пути | 200, пустое тело |
| DELETE /api/favorites/{userId}/{customPlaceId} | Оба ID в пути | 200, пустое тело |

При регистрации клиент отправляет логин в поле name. Для исключений RegistrationException сервер возвращает code и message. Занятые логин, телефон или почта дают 409, ошибки входа — 401, отсутствие пользователя или профиля — 404. Ошибки других обработчиков могут иметь другую структуру.

## Маршруты

Везде в таблице, кроме GET /public, добавляйте `?userId=ID`. Пути указаны относительно `/api/routes`.

| Метод и путь | Запрос | Успех |
|---|---|---|
| POST на базовый путь | name, description, publicRoute, placeIds | 200, маршрут |
| GET /my | Свои прогулки | 200, массив маршрутов |
| GET /public | Публичная подборка | 200, массив маршрутов |
| GET /{idRoute} | Детали | 200, маршрут |
| PUT /{idRoute} | name, description, publicRoute | 200, маршрут |
| DELETE /{idRoute} | Удаление | 204 |
| POST /{idRoute}/places/{idCustomPlace} | Добавление места | 200, маршрут |
| DELETE /{idRoute}/places/{idCustomPlace} | Удаление места | 200, маршрут |
| PUT /{idRoute}/places/order | Полный массив ID в новом порядке | 200, маршрут |

Пример создания на [демобазе](database.md) после регистрации. Подставьте возвращённый idUser в `POST /api/routes?userId=ID`.

```json
{"name":"Прогулка","description":"Две остановки","publicRoute":false,"placeIds":[1,2]}
```

Ответ содержит idRoute, name, description, publicRoute и places. В каждом элементе places есть idCustomPlace и position. Чтобы поменять точки местами, отправьте `[2,1]` без объекта-обёртки. Несовпадение состава даёт 400, повторное добавление места — 409, отсутствие маршрута — 404, попытка изменения с чужим ID владельца — 403.

## Прохождение

Базовый путь — `/api/completed-routes`. Все пять операций требуют параметр **idUser**, например `GET /api/completed-routes/count?idUser=2`.

| Метод и путь | Результат |
|---|---|
| GET на базовый путь | 200, ID пройденных маршрутов |
| GET /count | 200, количество |
| GET /{idRoute} | 200, true или false |
| PUT /{idRoute} | 204, отметка установлена |
| DELETE /{idRoute} | 204, отметка снята |

ID пользователя передаётся самим клиентом. [Ограничения безопасности](test-and-security.md) действуют и для приватных маршрутов.

## За пределами контроллеров

Ресурсы `/audio/**` выдаёт Spring MVC. Карты и пешеходные расчёты обслуживают [внешние сервисы](architecture.md). Метод POST /api/test встречается в Android-интерфейсе и тестах, соответствующего обработчика в backend нет.

Для проверки на новой локальной базе выполните из корня `pwsh -File docs/check-api.ps1 -Port 8080 -FreshDemo`. Скрипт создаёт пользователя и меняет данные. Условия запуска описаны в [протоколе](test-report.md).
