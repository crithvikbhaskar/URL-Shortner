package com.example.urlshortener.repository;

import com.example.urlshortener.entity.UrlLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UrlLogRepository extends JpaRepository<UrlLog, Long> {
}
