-- Flyway migration V1: create shortened_urls table and url_sequence for MySQL

CREATE TABLE IF NOT EXISTS shortened_urls (
  id BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  short_code VARCHAR(20) NOT NULL UNIQUE,
  original_url VARCHAR(2048) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at TIMESTAMP NULL,
  click_count BIGINT NOT NULL DEFAULT 0,
  last_accessed_at TIMESTAMP NULL,
  is_active BOOLEAN NOT NULL DEFAULT true,
  INDEX idx_short_code (short_code),
  INDEX idx_created_at (created_at),
  INDEX idx_active_clicks (is_active, click_count DESC),
  INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Sequence table used by the DatabaseSequenceIdGenerator
CREATE TABLE IF NOT EXISTS url_sequence (
  name VARCHAR(100) NOT NULL PRIMARY KEY,
  id BIGINT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Initialize sequence row for url_shortener
INSERT INTO url_sequence (name, id) VALUES ('url_shortener', 0) ON DUPLICATE KEY UPDATE id = id;
