package com.urlshort.urlshort.presentation.dto;

import com.urlshort.urlshort.domain.model.ShortenedUrl;

import java.time.LocalDateTime;

public class UrlAnalyticsResponse {
    private String shortCode;
    private String originalUrl;
    private Long clickCount;
    private LocalDateTime createdAt;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime expiresAt;
    private boolean isActive;
    private boolean isExpired;

    // Constructors
    public UrlAnalyticsResponse() {
    }

    /**
     * Factory method to create response from domain model
     */
    public static UrlAnalyticsResponse from(ShortenedUrl shortenedUrl) {
        UrlAnalyticsResponse response = new UrlAnalyticsResponse();
        response.shortCode = shortenedUrl.getShortCode();
        response.originalUrl = shortenedUrl.getOriginalUrl();
        response.clickCount = shortenedUrl.getClickCount();
        response.createdAt = shortenedUrl.getCreatedAt();
        response.lastAccessedAt = shortenedUrl.getLastAccessedAt();
        response.expiresAt = shortenedUrl.getExpiresAt();
        response.isActive = shortenedUrl.isActive();
        response.isExpired = shortenedUrl.isExpired();
        return response;
    }

    // Getters and setters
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

    public Long getClickCount() {
        return clickCount;
    }

    public void setClickCount(Long clickCount) {
        this.clickCount = clickCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }

    public void setLastAccessedAt(LocalDateTime lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isExpired() {
        return isExpired;
    }

    public void setExpired(boolean expired) {
        isExpired = expired;
    }
}
