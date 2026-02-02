-- MySQL Database Setup Script for URL Shortener
-- This script is automatically executed when the MySQL container starts

-- Create the main shortened_urls table
CREATE TABLE IF NOT EXISTS shortened_urls (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    short_code VARCHAR(20) NOT NULL UNIQUE,
    original_url VARCHAR(2048) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    click_count BIGINT NOT NULL DEFAULT 0,
    last_accessed_at TIMESTAMP NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    INDEX idx_short_code (short_code),
    INDEX idx_original_url (original_url(255)),
    INDEX idx_created_at (created_at),
    INDEX idx_active_clicks (is_active, click_count DESC),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create a view for active URLs
CREATE OR REPLACE VIEW active_urls AS
SELECT * FROM shortened_urls
WHERE is_active = true
  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP);

-- Create stored procedure to clean up expired URLs
DELIMITER //

CREATE PROCEDURE cleanup_expired_urls()
BEGIN
    DECLARE deleted_count INT DEFAULT 0;

    -- Soft delete expired URLs by setting is_active to false
    UPDATE shortened_urls
    SET is_active = false
    WHERE expires_at IS NOT NULL
      AND expires_at < CURRENT_TIMESTAMP
      AND is_active = true;

    SET deleted_count = ROW_COUNT();
    SELECT deleted_count AS urls_deactivated;
END//

DELIMITER ;

-- Insert sample data for testing (optional, comment out if not needed)
-- INSERT INTO shortened_urls (short_code, original_url, created_at, is_active)
-- VALUES
--     ('test123', 'https://www.example.com', CURRENT_TIMESTAMP, true),
--     ('demo456', 'https://www.google.com', CURRENT_TIMESTAMP, true);

-- Show table structure
DESCRIBE shortened_urls;
