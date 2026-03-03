CREATE TABLE shortened_urls (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    original_url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(20) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL,
    expires_at DATETIME,
    click_count INT DEFAULT 0
);

CREATE TABLE click_analytics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    short_url_id BIGINT,
    clicked_at DATETIME NOT NULL,
    FOREIGN KEY (short_url_id) REFERENCES shortened_urls(id)
);

CREATE TABLE url_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    action VARCHAR(50),
    url_id BIGINT,
    log_time DATETIME NOT NULL,
    details VARCHAR(255),
    FOREIGN KEY (url_id) REFERENCES shortened_urls(id)
);
