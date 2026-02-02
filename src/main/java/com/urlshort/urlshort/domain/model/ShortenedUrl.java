package com.urlshort.urlshort.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ShortenedUrl {

    private Long id;
    private String shortCode;
    private String originalUrl;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Long clickCount;
    private LocalDateTime lastAccessedAt;
    private boolean isActive;

    //Private constructor to enforce the use of the builder
    private ShortenedUrl() {
        this.clickCount = 0L;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
    }

    //Factory method to create a new ShortenedUrl
    public static ShortenedUrl create(String shortCode, String originalUrl, LocalDateTime expiresAt) {
        ShortenedUrl shortenedUrl = new ShortenedUrl();
        shortenedUrl.shortCode = shortCode;
        shortenedUrl.originalUrl = originalUrl;
        shortenedUrl.expiresAt = expiresAt;
        return shortenedUrl;
    }
    /**
     * Records a click/access to this shortened URL
     */
    public void recordClick() {
        this.clickCount++;
        this.lastAccessedAt = LocalDateTime.now();
    }

    //Check if the URL is expired
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    //Deactivate this shortened URL
    public void deactivate() {
        this.isActive = false;
    }

    //Check if the URL is accessible or not (check if active and not expired)
    public boolean isAccessible() {
        return isActive && !isExpired();
    }

    //Getters and Setters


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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ShortenedUrl that = (ShortenedUrl) o;
        return isActive == that.isActive && Objects.equals(id, that.id) && Objects.equals(shortCode, that.shortCode) && Objects.equals(originalUrl, that.originalUrl) && Objects.equals(createdAt, that.createdAt) && Objects.equals(expiresAt, that.expiresAt) && Objects.equals(clickCount, that.clickCount) && Objects.equals(lastAccessedAt, that.lastAccessedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, shortCode, originalUrl, createdAt, expiresAt, clickCount, lastAccessedAt, isActive);
    }

    @Override
    public String toString() {
        return "ShortenedUrl{" +
                "id=" + id +
                ", shortCode='" + shortCode + '\'' +
                ", originalUrl='" + originalUrl + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", clickCount=" + clickCount +
                ", lastAccessedAt=" + lastAccessedAt +
                ", isActive=" + isActive +
                '}';
    }
}
