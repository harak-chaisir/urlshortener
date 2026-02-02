package com.urlshort.urlshort.domain.service;

import com.urlshort.urlshort.domain.model.ShortenedUrl;

import java.time.LocalDateTime;
import java.util.List;

public interface UrlShortenerService {

        /**
         * Creates a shortened URL from an original URL with optional custom alias
         *
         * @param originalUrl the original long URL to shorten
         * @param customAlias optional custom short code (null for auto-generation)
         * @param expiresAt optional expiration date (null for no expiration)
         * @return the created ShortenedUrl
         * @throws IllegalArgumentException if URL is invalid or custom alias already exists
         */
        ShortenedUrl createShortUrl(String originalUrl, String customAlias, LocalDateTime expiresAt);

        /**
         * Retrieves the original URL from a short code and records the access
         *
         * @param shortCode the short code to resolve
         * @return the original URL
         * @throws UrlNotFoundException if short code doesn't exist
         * @throws UrlExpiredException if URL has expired
         */
        String resolveShortUrl(String shortCode);

        /**
         * Gets analytics data for a shortened URL
         *
         * @param shortCode the short code to get analytics for
         * @return the ShortenedUrl with analytics data
         * @throws UrlNotFoundException if short code doesn't exist
         */
        ShortenedUrl getUrlAnalytics(String shortCode);

        /**
         * Deactivates a shortened URL (soft delete)
         *
         * @param shortCode the short code to deactivate
         * @throws UrlNotFoundException if short code doesn't exist
         */
        void deactivateUrl(String shortCode);

        /**
         * Gets a list of most popular URLs based on click count
         *
         * @param limit maximum number of URLs to return
         * @return list of popular URLs sorted by click count descending
         */
        List<ShortenedUrl> getMostPopularUrls(int limit);
}
