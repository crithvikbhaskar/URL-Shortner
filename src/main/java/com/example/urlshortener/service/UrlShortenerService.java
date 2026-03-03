package com.example.urlshortener.service;

import com.example.urlshortener.dto.ShortenUrlRequest;
import com.example.urlshortener.dto.ShortenUrlResponse;
import com.example.urlshortener.dto.UrlAnalyticsResponse;
import com.example.urlshortener.entity.ClickAnalytics;
import com.example.urlshortener.entity.ShortenedUrl;
import com.example.urlshortener.entity.UrlLog;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.ClickAnalyticsRepository;
import com.example.urlshortener.repository.ShortenedUrlRepository;
import com.example.urlshortener.repository.UrlLogRepository;
import com.example.urlshortener.util.ShortCodeGenerator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UrlShortenerService {
    private final ShortenedUrlRepository urlRepository;
    private final ClickAnalyticsRepository analyticsRepository;
    private final UrlLogRepository logRepository;
    private final ShortCodeGenerator codeGenerator;

    public ShortenUrlResponse createShortUrl(ShortenUrlRequest request) {
        String code = request.getCustomAlias();
        if (code != null && !code.isBlank()) {
            if (urlRepository.existsByShortCode(code)) {
                throw new IllegalArgumentException("Custom alias already exists");
            }
        } else {
            do {
                code = codeGenerator.generate();
            } while (urlRepository.existsByShortCode(code));
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = null;
        if (request.getExpiresAt() != null && !request.getExpiresAt().isBlank()) {
            try {
                expiresAt = LocalDateTime.parse(request.getExpiresAt());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid expiresAt format. Use ISO_LOCAL_DATE_TIME.");
            }
        }
        ShortenedUrl url = ShortenedUrl.builder()
                .originalUrl(request.getOriginalUrl())
                .shortCode(code)
                .createdAt(now)
                .expiresAt(expiresAt)
                .clickCount(0)
                .build();
        urlRepository.save(url);
        logRepository.save(UrlLog.builder()
                .action("CREATE")
                .shortenedUrl(url)
                .logTime(now)
                .details("Short URL created")
                .build());
        return new ShortenUrlResponse(
                "/" + code,
                url.getOriginalUrl(),
                code,
                url.getCreatedAt().toString(),
                expiresAt != null ? expiresAt.toString() : null
        );
    }

    @Transactional
    public String getOriginalUrlAndTrack(String code) {
        ShortenedUrl url = urlRepository.findByShortCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResourceNotFoundException("Short URL has expired");
        }
        url.setClickCount(url.getClickCount() + 1);
        urlRepository.save(url);
        analyticsRepository.save(ClickAnalytics.builder()
                .shortenedUrl(url)
                .clickedAt(LocalDateTime.now())
                .build());
        return url.getOriginalUrl();
    }

    public UrlAnalyticsResponse getAnalytics(String code) {
        ShortenedUrl url = urlRepository.findByShortCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        List<ClickAnalytics> analytics = analyticsRepository.findByShortenedUrl(url);
        UrlAnalyticsResponse resp = new UrlAnalyticsResponse();
        resp.setShortCode(code);
        resp.setOriginalUrl(url.getOriginalUrl());
        resp.setClickCount(url.getClickCount());
        resp.setCreatedAt(url.getCreatedAt().toString());
        resp.setExpiresAt(url.getExpiresAt() != null ? url.getExpiresAt().toString() : null);
        resp.setClickTimestamps(analytics.stream()
                .map(a -> a.getClickedAt().toString())
                .collect(Collectors.toList()));
        return resp;
    }

    public void deleteShortUrl(String code) {
        ShortenedUrl url = urlRepository.findByShortCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        urlRepository.delete(url);
        logRepository.save(UrlLog.builder()
                .action("DELETE")
                .shortenedUrl(url)
                .logTime(LocalDateTime.now())
                .details("Short URL deleted")
                .build());
    }

    public List<ShortenUrlResponse> searchUrls(String query) {
        List<ShortenedUrl> urls = urlRepository.findByOriginalUrlContainingIgnoreCase(query);
        return urls.stream().map(url -> new ShortenUrlResponse(
                "/" + url.getShortCode(),
                url.getOriginalUrl(),
                url.getShortCode(),
                url.getCreatedAt().toString(),
                url.getExpiresAt() != null ? url.getExpiresAt().toString() : null
        )).collect(Collectors.toList());
    }
}
