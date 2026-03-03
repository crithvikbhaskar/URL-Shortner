package com.example.urlshortener.repository;

import com.example.urlshortener.entity.ClickAnalytics;
import com.example.urlshortener.entity.ShortenedUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClickAnalyticsRepository extends JpaRepository<ClickAnalytics, Long> {
    List<ClickAnalytics> findByShortenedUrl(ShortenedUrl shortenedUrl);
}
