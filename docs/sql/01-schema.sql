-- MySQL 8.0. Только для новой пустой учебной базы, выбранной через USE.
-- Не применять к существующим данным. При совпадении имён остановить импорт.
SET NAMES utf8mb4;

CREATE TABLE users (
  id_user BIGINT AUTO_INCREMENT PRIMARY KEY,
  login VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE user_information (
  id_user BIGINT PRIMARY KEY,
  name VARCHAR(20) NOT NULL,
  lastname VARCHAR(50),
  surname VARCHAR(50),
  phonenumber VARCHAR(11) NOT NULL UNIQUE,
  email VARCHAR(150) NOT NULL UNIQUE,
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE custom_places (
  id_custom_place BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  address VARCHAR(255),
  latitude DOUBLE,
  longitude DOUBLE,
  category VARCHAR(255),
  image_url VARCHAR(1000),
  website_url VARCHAR(1000),
  wikipedia_url VARCHAR(500),
  audio_url VARCHAR(2048)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE routes (
  id_route INT AUTO_INCREMENT PRIMARY KEY,
  id_user BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  is_public BOOLEAN NOT NULL DEFAULT FALSE,
  description TEXT,
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE favorites (
  id_user BIGINT NOT NULL,
  id_custom_place BIGINT NOT NULL,
  PRIMARY KEY (id_user, id_custom_place),
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE,
  FOREIGN KEY (id_custom_place) REFERENCES custom_places(id_custom_place) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE route_places (
  id_route INT NOT NULL,
  id_custom_place BIGINT NOT NULL,
  `position` INT NOT NULL,
  PRIMARY KEY (id_route, id_custom_place),
  INDEX ix_route_position (id_route, `position`),
  FOREIGN KEY (id_route) REFERENCES routes(id_route) ON DELETE CASCADE,
  FOREIGN KEY (id_custom_place) REFERENCES custom_places(id_custom_place) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE completed_routes (
  id_user BIGINT NOT NULL,
  id_route INT NOT NULL,
  completed_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id_user, id_route),
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE,
  FOREIGN KEY (id_route) REFERENCES routes(id_route) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
