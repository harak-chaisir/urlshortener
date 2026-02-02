-- PostgreSQL Database Setup Script for URL Shortener
-- Run this script before starting the application in production mode

-- Create database (run as postgres superuser)
-- CREATE DATABASE urlshortdb;
-- CREATE USER urlshort WITH PASSWORD 'changeme';
-- GRANT ALL PRIVILEGES ON DATABASE urlshortdb TO urlshort;

-- Connect to the database
-- \c urlshortdb

-- Create the sequence for ID generation
-- This sequence is used by both the entity ID and the ID generator service
-- CACHE 50 improves performance by pre-allocating IDs in memory
CREATE SEQUENCE IF NOT EXISTS url_shortener_id_seq
    START 1
    INCREMENT BY 1
    CACHE 50;

-- Grant usage on sequence to application user
-- GRANT USAGE, SELECT ON SEQUENCE url_shortener_id_seq TO urlshort;

-- Create the main shortened_urls table
CREATE TABLE IF NOT EXISTS shortened_urls (
    id BIGINT PRIMARY KEY DEFAULT nextval('url_shortener_id_seq'),
    short_code VARCHAR(20) NOT NULL UNIQUE,
    original_url VARCHAR(2048) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP,
    click_count BIGINT NOT NULL DEFAULT 0,
    last_accessed_at TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true
);

-- Create indexes for performance
-- Unique index on short_code (primary lookup key)
CREATE UNIQUE INDEX IF NOT EXISTS idx_short_code ON shortened_urls(short_code);

-- Index on original_url for duplicate detection
CREATE INDEX IF NOT EXISTS idx_original_url ON shortened_urls(original_url);

-- Index on created_at for time-based queries
CREATE INDEX IF NOT EXISTS idx_created_at ON shortened_urls(created_at);

-- Composite index for analytics queries (active URLs sorted by clicks)
CREATE INDEX IF NOT EXISTS idx_active_clicks ON shortened_urls(is_active, click_count DESC);

-- Index on expires_at for cleanup jobs
CREATE INDEX IF NOT EXISTS idx_expires_at ON shortened_urls(expires_at) WHERE expires_at IS NOT NULL;

-- Grant permissions to application user
-- GRANT ALL PRIVILEGES ON TABLE shortened_urls TO urlshort;

-- Optional: Create a view for active URLs
CREATE OR REPLACE VIEW active_urls AS
SELECT * FROM shortened_urls
WHERE is_active = true
  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP);

-- GRANT SELECT ON active_urls TO urlshort;

-- Optional: Create a function to clean up expired URLs (run periodically via cron or scheduler)
CREATE OR REPLACE FUNCTION cleanup_expired_urls()
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    -- Soft delete expired URLs by setting is_active to false
    UPDATE shortened_urls
    SET is_active = false
    WHERE expires_at IS NOT NULL
      AND expires_at < CURRENT_TIMESTAMP
      AND is_active = true;

    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- Example: Schedule cleanup to run every hour (requires pg_cron extension)
-- SELECT cron.schedule('cleanup-expired-urls', '0 * * * *', 'SELECT cleanup_expired_urls();');

-- Verify setup
SELECT
    'url_shortener_id_seq' AS object_name,
    'sequence' AS object_type,
    last_value AS current_value
FROM url_shortener_id_seq
UNION ALL
SELECT
    'shortened_urls' AS object_name,
    'table' AS object_type,
    COUNT(*)::TEXT AS current_value
FROM shortened_urls;
