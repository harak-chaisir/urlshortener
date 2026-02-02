package com.urlshort.urlshort.infrastructure.persistence.repository;

import com.urlshort.urlshort.infrastructure.persistence.entity.ShortenedUrlEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaShortenedUrlRepository extends JpaRepository<ShortenedUrlEntity, Long> {

    /**
     * Finds a shortened URL entity by its short code
     */
    Optional<ShortenedUrlEntity> findByShortCode(String shortCode);

    /**
     * Finds a shortened URL entity by its original URL
     */
    Optional<ShortenedUrlEntity> findByOriginalUrl(String originalUrl);

    /**
     * Checks if a short code already exists
     */
    boolean existsByShortCode(String shortCode);

    /**
     * Finds all active URLs (not expired and is_active = true)
     * Note: This doesn't filter by expiration date - that logic is in the service layer
     */
    @Query("SELECT u FROM ShortenedUrlEntity u WHERE u.isActive = true")
    List<ShortenedUrlEntity> findAllActive();

    /**
     * Deletes a shortened URL by its short code
     */
    void deleteByShortCode(String shortCode);

    /**
     * Finds URLs with click count greater than specified value
     */
    List<ShortenedUrlEntity> findByClickCountGreaterThan(Long minClicks);
}
