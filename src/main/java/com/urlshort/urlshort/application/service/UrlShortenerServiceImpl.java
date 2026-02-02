package com.urlshort.urlshort.application.service;

import com.urlshort.urlshort.domain.exception.UrlNotFoundException;
import com.urlshort.urlshort.domain.model.ShortenedUrl;
import com.urlshort.urlshort.domain.repository.ShortenedUrlRepository;
import com.urlshort.urlshort.domain.service.UrlShortenerService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.InvalidUrlException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private final ShortenedUrlRepository repository;
    private final IdGeneratorService idGeneratorService;
    private final UrlShortCodeGenerator shortCodeGenerator;

    public UrlShortenerServiceImpl(
            ShortenedUrlRepository repository,
            IdGeneratorService idGeneratorService) {
        this.repository = repository;
        this.idGeneratorService = idGeneratorService;
        this.shortCodeGenerator = new UrlShortCodeGenerator();
    }

    @Override
    public ShortenedUrl createShortUrl(String originalUrl, String customAlias, LocalDateTime expiresAt) {
        validateUrl(originalUrl);

        String shortCode;
        if (customAlias != null && !customAlias.isEmpty()) {
            validateCustomAlias(customAlias);
            if (repository.existsByShortCode(customAlias)) {
                throw new IllegalArgumentException("Custom alias already exists: " + customAlias);
            }
            shortCode = customAlias;
        } else {
            // Generate collision-free short code using unique ID + Base62 encoding
            // No collision detection needed - uniqueness guaranteed by ID generator
            long uniqueId = idGeneratorService.nextId();
            shortCode = shortCodeGenerator.encodeToBase62(uniqueId);
        }

        ShortenedUrl shortenedUrl = ShortenedUrl.create(shortCode, originalUrl, expiresAt);
        return repository.save(shortenedUrl);
    }

    @Override
    @Cacheable(value = "shortUrls", key = "#shortCode")
    @Transactional(readOnly = true)
    public String resolveShortUrl(String shortCode) {
        ShortenedUrl shortenedUrl = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        // Check if URL is accessible (not expired and active)
        if (!shortenedUrl.isAccessible()) {
            if (shortenedUrl.isExpired()) {
                throw new RuntimeException(shortCode);
            }
            throw new UrlNotFoundException(shortCode);
        }

        // Record the click/access
        // Note: This will need optimization for high-volume scenarios
        // Consider async event queue or Redis counter for production
        shortenedUrl.recordClick();
        repository.save(shortenedUrl);

        return shortenedUrl.getOriginalUrl();
    }

    @Override
    public ShortenedUrl getUrlAnalytics(String shortCode) {
        return null;
    }

    @Override
    public void deactivateUrl(String shortCode) {

    }

    @Override
    public List<ShortenedUrl> getMostPopularUrls(int limit) {
        return List.of();
    }

    /**
     * Validates that the provided URL is valid and well-formed
     */
    private void validateUrl(String urlString) {
        if (urlString == null || urlString.trim().isEmpty()) {
            throw new InvalidUrlException("URL cannot be null or empty");
        }

        try {
           URI uri =  new URI(urlString);

           if (uri.getScheme() == null) {
               throw new InvalidUrlException("URL missing scheme (e.g., http/https)");
           }
        } catch (URISyntaxException | IllegalArgumentException e) {
            throw new InvalidUrlException("Invalid URL format: " + urlString, e);
        }
    }

    /**
     * Validates that the custom alias meets requirements
     */
    private void validateCustomAlias(String alias) {
        if (alias.length() < 3 || alias.length() > 20) {
            throw new IllegalArgumentException("Custom alias must be between 3 and 20 characters");
        }

        if (!alias.matches("^[a-zA-Z0-9_-]+$")) {
            throw new IllegalArgumentException("Custom alias can only contain letters, numbers, hyphens, and underscores");
        }
    }
}
