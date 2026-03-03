# URL Shortener Service

A simple backend URL shortener built with Java 17, Spring Boot, MySQL, and JPA. Designed for backend internship portfolio and learning.

## Features
- Shorten long URLs
- Redirect to original URLs
- Track click counts
- Store creation and expiration dates
- Custom alias support
- URL analytics
- Delete shortened URLs
- Search existing URLs

## Tech Stack
- Java 17
- Spring Boot
- MySQL
- Spring Data JPA
- Maven
- Lombok
- REST APIs

## Folder Structure
```
src/main/java/com/example/urlshortener/
  controller/
  service/
  repository/
  entity/
  dto/
  exception/
  util/
src/main/resources/
  application.properties
pom.xml
README.md
```

## Database Schema
```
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
```

## API Endpoints
| Method | Endpoint                | Description                       |
|--------|-------------------------|-----------------------------------|
| POST   | /api/shorten            | Create short URL                  |
| GET    | /{shortCode}            | Redirect to original URL          |
| GET    | /api/analytics/{code}   | Get analytics for a short URL     |
| DELETE | /api/delete/{code}      | Delete a short URL                |
| GET    | /api/search             | Search existing URLs              |

## Example Postman Requests
**Create Short URL**
POST /api/shorten
```
{
  "originalUrl": "https://www.example.com",
  "customAlias": "myalias", // optional
  "expiresAt": "2026-03-30T23:59:59" // optional
}
```

**Redirect**
GET /myalias

**Get Analytics**
GET /api/analytics/myalias

**Delete Short URL**
DELETE /api/delete/myalias

**Search URLs**
GET /api/search?query=example

## How to Run
1. Create a MySQL database named `url_shortener_db`.
2. Update `application.properties` with your MySQL username and password.
3. Run `mvn spring-boot:run`.
4. Test APIs using Postman.

## Contribution Timeline
See commit history for a realistic student development pattern in March 2026.
