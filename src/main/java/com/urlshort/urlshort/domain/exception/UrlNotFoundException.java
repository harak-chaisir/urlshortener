package com.urlshort.urlshort.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

public class UrlNotFoundException extends RuntimeException {
    private final String shortCode;

    public UrlNotFoundException(String shortCode) {
        super(String.format("URL with short code '%s' not found", shortCode));
        this.shortCode = shortCode;
    }
    public String getShortCode() {
        return shortCode;
    }

//    /**
//     * Handles UrlExpiredException - returns 410 GONE
//     */
//    @ExceptionHandler(UrlExpiredException.class)
//    public ResponseEntity<ErrorResponse> handleUrlExpiredException(UrlExpiredException ex) {
//        ErrorResponse errorResponse = new ErrorResponse(
//                HttpStatus.GONE.value(),
//                ex.getMessage(),
//                LocalDateTime.now()
//        );
//        return ResponseEntity.status(HttpStatus.GONE).body(errorResponse);
//    }
}
