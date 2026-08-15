# URL Shortener REST API

A high-performance, lightweight URL Shortener REST API built with **Java 17**, **Spring Boot**, **Spring Data JPA**, and **MySQL**. It generates compact, URL-safe short links using Base62 encoding and provides redirection with click analytics.

## Features

- **URL Shortening:** Encodes auto-incrementing database IDs into Base62 strings.
- **HTTP 302 Redirection:** Intercepts short codes and redirects users to original destination URLs.
- **Click Analytics:** Tracks total click counts per shortened link atomically in MySQL.
- **Input Validation:** Validates URL syntax using Apache Commons Validator before persistence.
- **Global Error Handling:** Returns standardized JSON error responses for invalid URLs (`400 Bad Request`) or missing links (`404 Not Found`).

## Tech Stack

| **Language** | Java |
| **Framework** | Spring Boot |
| **Database** | MySQL |
| **ORM / Data Access** | Spring Data JPA / Hibernate |
| **Build Tool** | Apache Maven |
| **Utilities** | Lombok, Apache Commons Validator |

## API Endpoints

### 1. Shorten a URL
- **Endpoint:** `POST /api/v1/urls`
- **Request Body:**
  ```json
  {
    "originalUrl": "[https://example.com/articles/2026/how-to-build-microservices](https://example.com/articles/2026/how-to-build-microservices)"
  }
Response: 
  {
  "shortCode": "1",
  "shortUrl": "http://localhost:8080/1",
  "originalUrl": "[https://example.com/articles/2026/how-to-build-microservices](https://example.com/articles/2026/how-to-build-microservices)",
  "clickCount": 0,
  "createdAt": "2026-08-15T13:42:00"
}

### 2. Redirect to original URL
- **Endpoint:** GET /{shortcode}
Response (302 Found):

Header: Location: https://example.com/articles/2026/how-to-build-microservices

### 3. Analytics / Click Statistics
- **Endpoint:** `POST /api/v1/urls/{shortcode}/stats`
- Response: 200 OK
{
  "shortCode": "1",
  "shortUrl": "http://localhost:8080/1",
  "originalUrl": "[https://example.com/articles/2026/how-to-build-microservices](https://example.com/articles/2026/how-to-build-microservices)",
  "clickCount": 12,
  "createdAt": "2026-08-15T13:42:00"

}

GETTING STARTED 
1. Clone the repository
   git clone [https://github.com/YOUR_USERNAME/url-shortener.git](https://github.com/ysimran22/URL_Shortener.git)
cd url-shortener

2. Create database
   CREATE DATABASE url_shortener_db;

3. Configure database credentials
   spring.datasource.url=jdbc:mysql://localhost:3306/url_shortener_db?useSSL=false&serverTimezone=UTC
  spring.datasource.username=YOUR_MYSQL_USERNAME
  spring.datasource.password=YOUR_MYSQL_PASSWORD

4. Run the application
   mvn spring-boot:run

   the application will start at port 8080
