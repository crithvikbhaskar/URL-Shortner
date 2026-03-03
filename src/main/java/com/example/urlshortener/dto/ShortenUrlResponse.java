package com.example.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ShortenUrlResponse {
    private String shortUrl;
    private String originalUrl;
    private String shortCode;
    private String createdAt;
    private String expiresAt;
}
