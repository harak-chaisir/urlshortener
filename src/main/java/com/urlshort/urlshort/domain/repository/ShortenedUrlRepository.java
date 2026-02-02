package com.urlshort.urlshort.domain.repository;

import com.urlshort.urlshort.domain.model.ShortenedUrl;

import java.util.List;
import java.util.Optional;

public interface ShortenedUrlRepository {
    /**
     * Saves a shortened URL to the repository
     *
     * @param shortenedUrl the URL to save
     * @return the saved URL with generated ID
     */
    ShortenedUrl save(ShortenedUrl shortenedUrl);

    /**
     * Finds a shortened URL by its short code
     *
     * @param shortCode the unique short code
     * @return Optional containing the URL if found, empty otherwise
     */
    Optional<ShortenedUrl> findByShortCode(String shortCode);

    /**
     * Finds a shortened URL by its original URL
     * Useful for checking if a URL has already been shortened
     *
     * @param originalUrl the original long URL
     * @return Optional containing the URL if found, empty otherwise
     */
    Optional<ShortenedUrl> findByOriginalUrl(String originalUrl);

    /**
     * Checks if a short code already exists in the repository
     *
     * @param shortCode the short code to check
     * @return true if exists, false otherwise
     */
    boolean existsByShortCode(String shortCode);

    /**
     * Finds all active URLs (not expired, not deactivated)
     *
     * @return list of active URLs
     */
    List<ShortenedUrl> findAllActive();

    /**
     * Deletes a shortened URL by its short code
     *
     * @param shortCode the short code of the URL to delete
     */
    void deleteByShortCode(String shortCode);

    /**
     * Finds URLs by click count greater than specified value
     * Useful for analytics - finding popular URLs
     *
     * @param minClicks minimum click count
     * @return list of URLs with clicks >= minClicks
     */
    List<ShortenedUrl> findByClickCountGreaterThan(Long minClicks);
}
