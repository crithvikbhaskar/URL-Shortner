package com.example.urlshortener.dto;

import lombok.Data;
import java.util.List;

@Data
public class UrlAnalyticsResponse {
    private String shortCode;
    private String originalUrl;
    private int clickCount;
    private String createdAt;
    private String expiresAt;
    private List<String> clickTimestamps;
}
