package com.example.urlshortener.controller;

import com.example.urlshortener.dto.ShortenUrlRequest;
import com.example.urlshortener.dto.ShortenUrlResponse;
import com.example.urlshortener.dto.UrlAnalyticsResponse;
import com.example.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class UrlShortenerController {
    private final UrlShortenerService urlService;

    @PostMapping("/api/shorten")
    public ResponseEntity<ShortenUrlResponse> createShortUrl(@Valid @RequestBody ShortenUrlRequest request) {
        return ResponseEntity.ok(urlService.createShortUrl(request));
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        String originalUrl = urlService.getOriginalUrlAndTrack(shortCode);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Location", originalUrl);
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @GetMapping("/api/analytics/{code}")
    public ResponseEntity<UrlAnalyticsResponse> getAnalytics(@PathVariable String code) {
        return ResponseEntity.ok(urlService.getAnalytics(code));
    }

    @DeleteMapping("/api/delete/{code}")
    public ResponseEntity<?> deleteShortUrl(@PathVariable String code) {
        urlService.deleteShortUrl(code);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/search")
    public ResponseEntity<List<ShortenUrlResponse>> searchUrls(@RequestParam String query) {
        return ResponseEntity.ok(urlService.searchUrls(query));
    }
}
