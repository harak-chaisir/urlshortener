package com.urlshort.urlshort.presentation;

import com.urlshort.urlshort.domain.model.ShortenedUrl;
import com.urlshort.urlshort.domain.service.UrlShortenerService;
import com.urlshort.urlshort.presentation.dto.CreateShortUrlRequest;
import com.urlshort.urlshort.presentation.dto.ShortUrlResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1")
public class UrlShortenerController {

    private final UrlShortenerService urlShortenerService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public UrlShortenerController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    /**
     * Creates a new shortened URL
     * <p>
     * POST /api/v1/urls
     * Request body: { "originalUrl": "<a href="https://example.com">...</a>", "customAlias": "optional", "expiresAt": "optional" }
     *
     * @return 201 CREATED with shortened URL details
     */
    @PostMapping("/urls")
    public ResponseEntity<ShortUrlResponse> createShortUrl(@Valid @RequestBody CreateShortUrlRequest request) {
        ShortenedUrl shortenedUrl = urlShortenerService.createShortUrl(
                request.getOriginalUrl(),
                request.getCustomAlias(),
                request.getExpiresAt()
        );

        ShortUrlResponse response = ShortUrlResponse.from(shortenedUrl, baseUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    /**
     * Redirects to the original URL for the given short code
     * <p>
     * GET /{shortCode}
     */
    @GetMapping("/{shortCode}")
    public  void redirectToOriginalUrl(@PathVariable String shortCode, HttpServletResponse httpServletResponse) throws IOException {
        String originalUrl = urlShortenerService.resolveShortUrl(shortCode);
        System.out.println("Redirecting to: " + originalUrl);
        httpServletResponse.sendRedirect(originalUrl);
    }
}
