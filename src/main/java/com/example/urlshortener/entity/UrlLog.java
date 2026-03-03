package com.example.urlshortener.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "url_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrlLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "url_id")
    private ShortenedUrl shortenedUrl;

    @Column(nullable = false)
    private LocalDateTime logTime;

    private String details;
}
