package com.urlshort.urlshort.presentation.dto;

import com.urlshort.urlshort.domain.model.ShortenedUrl;

import java.time.LocalDateTime;

public class ShortUrlResponse {

    private String shortCode;
    private String shortUrl;
    private String originalUrl;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    // Constructors
    public ShortUrlResponse() {
    }

    public ShortUrlResponse(String shortCode, String shortUrl, String originalUrl,
                            LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.originalUrl = originalUrl;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    /**
     * Factory method to create response from domain model
     */
    public static ShortUrlResponse from(ShortenedUrl shortenedUrl, String baseUrl) {
        String shortUrl = baseUrl + "/" + shortenedUrl.getShortCode();
        return new ShortUrlResponse(
                shortenedUrl.getShortCode(),
                shortUrl,
                shortenedUrl.getOriginalUrl(),
                shortenedUrl.getCreatedAt(),
                shortenedUrl.getExpiresAt()
        );
    }

    // Getters and setters
    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public void setShortUrl(String shortUrl) {
        this.shortUrl = shortUrl;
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
}
