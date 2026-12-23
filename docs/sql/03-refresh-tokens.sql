-- Выполнить один раз после 01-schema.sql в выбранной базе.
-- Для существующей базы согласовать применение с её владельцем.
CREATE TABLE refresh_sessions (
  session_id VARCHAR(36) PRIMARY KEY,
  id_user BIGINT NOT NULL,
  expires_at BIGINT NOT NULL,
  revoked BOOLEAN NOT NULL DEFAULT FALSE,
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE refresh_tokens (
  token_hash CHAR(64) PRIMARY KEY,
  session_id VARCHAR(36) NOT NULL,
  used BOOLEAN NOT NULL DEFAULT FALSE,
  FOREIGN KEY (session_id) REFERENCES refresh_sessions(session_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
