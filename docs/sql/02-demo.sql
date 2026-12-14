-- Один раз после 01-schema.sql. Синтетические точки, не туристические сведения.
-- Автор публичного примера без рабочего пароля. Для входа зарегистрируйте свой аккаунт.
SET NAMES utf8mb4;
START TRANSACTION;
INSERT INTO users (login, password) VALUES ('DemoCatalog', '!disabled!');
SET @author = LAST_INSERT_ID();
INSERT INTO custom_places (name, description, latitude, longitude, category, audio_url)
VALUES ('Учебная точка А', 'Проверка аудиоплеера', 59.9302, 30.3501, 'Демо', '/audio/test.mp3');
SET @a = LAST_INSERT_ID();
INSERT INTO custom_places (name, description, latitude, longitude, category)
VALUES ('Учебная точка Б', 'Карточка без записи', 59.9321, 30.3541, 'Демо');
SET @b = LAST_INSERT_ID();
INSERT INTO routes (id_user, name, is_public, description)
VALUES (@author, 'Пробная прогулка', TRUE, 'Две учебные точки');
INSERT INTO route_places (id_route, id_custom_place, `position`)
VALUES (LAST_INSERT_ID(), @a, 1), (LAST_INSERT_ID(), @b, 2);
COMMIT;

SELECT r.name AS route_name, p.name AS place_name, rp.`position`, p.audio_url
FROM routes r JOIN route_places rp USING (id_route)
JOIN custom_places p USING (id_custom_place)
WHERE r.id_user = @author ORDER BY rp.`position`;
