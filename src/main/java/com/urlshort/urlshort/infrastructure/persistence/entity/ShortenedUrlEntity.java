package com.urlshort.urlshort.infrastructure.persistence.entity;

import com.urlshort.urlshort.domain.model.ShortenedUrl;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "shortened_urls", indexes = {
        @Index(name = "idx_short_code", columnList = "short_code", unique = true),
        // removed idx_original_url to avoid MySQL index length issues on long URLs
        @Index(name = "idx_created_at", columnList = "created_at"),
        @Index(name = "idx_active_clicks", columnList = "is_active, click_count")
})
public class ShortenedUrlEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, unique = true, length = 20)
    private String shortCode;

    @Column(name = "original_url", nullable = false, length = 2048)
    private String originalUrl;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "click_count", nullable = false)
    private Long clickCount = 0L;

    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    //Convert JPS entity to domain model
    public ShortenedUrl toDomainModel() {
        ShortenedUrl shortenedUrl = ShortenedUrl.create(this.shortCode, this.originalUrl, this.expiresAt);
        shortenedUrl.setId(this.id);
        shortenedUrl.setCreatedAt(this.createdAt);
        shortenedUrl.setClickCount(this.clickCount);
        shortenedUrl.setLastAccessedAt(this.lastAccessedAt);
        if (!this.isActive) {
            shortenedUrl.deactivate();
        }
        return shortenedUrl;
    }

    //Create JPA entity from domain model
    public static ShortenedUrlEntity fromDomainModel(ShortenedUrl shortenedUrl) {
        ShortenedUrlEntity entity = new ShortenedUrlEntity();
        entity.id = shortenedUrl.getId();
        entity.shortCode = shortenedUrl.getShortCode();
        entity.originalUrl = shortenedUrl.getOriginalUrl();
        entity.createdAt = shortenedUrl.getCreatedAt();
        entity.expiresAt = shortenedUrl.getExpiresAt();
        entity.clickCount = shortenedUrl.getClickCount();
        entity.lastAccessedAt = shortenedUrl.getLastAccessedAt();
        entity.isActive = shortenedUrl.isActive();
        return entity;
    }

    /**
     * Updates this entity from domain model (for updates)
     */
    public void updateFromDomainModel(ShortenedUrl shortenedUrl) {
        this.clickCount = shortenedUrl.getClickCount();
        this.lastAccessedAt = shortenedUrl.getLastAccessedAt();
        this.isActive = shortenedUrl.isActive();
    }

    // Default constructor for JPA
    public ShortenedUrlEntity() {
    }

    //getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public void setClickCount(Long clickCount) {
        this.clickCount = clickCount;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }

    public void setLastAccessedAt(LocalDateTime lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
