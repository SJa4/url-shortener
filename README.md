# High-Concurrency URL Shortener

A highly scalable, performant URL Shortener API built to demonstrate core system design principles. This 1-Day MVP takes a long URL, hashes it into a 7-character Base62 alias, and redirects users seamlessly while preventing API abuse.

## 🎯 Purpose
This project brings a classic system design interview question to life. It demonstrates practical backend strengths including:
- **Base62 Encoding & Collision Handling** for generating short aliases.
- **Cache-Aside Pattern** using Redis to ensure fast read paths for redirects without overwhelming the database.
- **Token-Bucket Rate Limiting** using Bucket4j to block malicious users or scrapers.

## 🚀 Tech Stack
- **Java 21** & **Spring Boot 3.3.x**
- **PostgreSQL 15** (Persistent Storage)
- **Redis 7** (Caching Layer)
- **Bucket4j** (API Rate Limiting)
- **Docker Compose** (Infrastructure)

---

## ⚙️ How to Run on Your Machine

### Prerequisites
- **Java 21** installed (`java -version`)
- **Docker** and **Docker Compose** installed and running
- **Maven** (optional, you can use the embedded `./mvnw` wrapper)

### Step 1: Start the Infrastructure
Spin up PostgreSQL and Redis in the background using Docker Compose:
```bash
docker-compose up -d
```
*(You can verify they are running with `docker ps`)*

### Step 2: Build the Application
Compile the Java code and package it into a standalone executable JAR file:
```bash
./mvnw clean package -DskipTests
```

### Step 3: Run the Application
Start the Spring Boot server:
```bash
java -jar target/shortener-0.0.1-SNAPSHOT.jar
```
The server will start on `http://localhost:8080`.

---

## 📖 Usage

### 1. Create a Short URL (POST)
Send a JSON payload containing the original URL.
```bash
curl -X POST -H "Content-Type: application/json" \
     -d '{"url": "https://docs.spring.io/spring-boot/index.html"}' \
     http://localhost:8080/api/shorten
```
**Response:**
```json
{
  "shortUrl": "http://localhost:8080/aBcDeFg"
}
```

### 2. Use the Short URL (GET)
Open the generated short URL in your browser, or use cURL to see the HTTP 302 Redirect.
```bash
curl -i http://localhost:8080/aBcDeFg
```
*(Observe the response headers. The `Location` header points to the original URL!)*

### 3. Test Rate Limiting
Try hitting the API more than 50 times in one minute. On the 51st request, you will receive an `HTTP 429 Too Many Requests` error.

---

## 🧠 Architecture: The Role of Database & Redis

### Database (PostgreSQL) - The Source of Truth
PostgreSQL acts as the persistent storage layer. It guarantees ACID properties and ensures data integrity.
- **Role:** Safely stores the mapping between the original URL and the short alias.
- **Why it's needed:** If the server crashes or the cache is cleared, data is not lost. The database enforces the `UNIQUE` constraint on the alias column, preventing critical system errors.

### Cache (Redis) - The Speed Booster
URL shorteners are heavily "read-heavy" systems (e.g., 99% reads, 1% writes). Querying a relational database for every single redirect would cause bottlenecks.
- **Role:** Implements the **Cache-Aside Pattern**. When a user requests a short URL, the system checks Redis first. If it's there (Cache Hit), it redirects instantly. If it's not (Cache Miss), it fetches it from PostgreSQL, saves it to Redis, and then redirects.
- **Why it's needed:** Reduces database load drastically and drops redirection latency to single-digit milliseconds.

---

## 📂 Project Structure & File Meanings

```text
shortener/
├── docker-compose.yml           # Defines the Docker containers (Postgres, Redis)
├── pom.xml                      # Maven dependencies and build configuration
└── src/
    ├── main/
    │   ├── resources/
    │   │   └── application.yml  # DB credentials, server port, Hibernate & Redis configs
    │   └── java/com/example/shortener/
    │       ├── ShortenerApplication.java     # The main Spring Boot entry point (@EnableCaching)
    │       ├── config/
    │       │   └── RedisConfig.java          # Configures Redis to store clean strings instead of byte-prefixes
    │       ├── controller/
    │       │   └── UrlController.java        # Exposes the REST API endpoints (/api/shorten and /{alias})
    │       ├── domain/
    │       │   ├── UrlEntity.java            # JPA Entity mapping to the 'urls' table in PostgreSQL
    │       │   └── UrlRequest.java           # DTO Record for parsing incoming JSON requests
    │       ├── filter/
    │       │   └── RateLimitFilter.java      # Intercepts web requests to enforce the Bucket4j 50 req/min rule
    │       ├── repository/
    │       │   └── UrlRepository.java        # Spring Data interface for Postgres CRUD operations
    │       └── service/
    │           ├── UrlShortenerService.java  # Business logic: MD5 hashing, Base62 encoding, collision handling
    │           └── RedirectService.java      # Handles fetching the URL with @Cacheable Redis integration
```

---

## 🚀 Future Advancements
To take this MVP to production-scale, the following features could be implemented:

1. **Distributed Rate Limiting:** Instead of using an in-memory `ConcurrentHashMap` for Bucket4j, back Bucket4j with Redis so rate limits are shared across a cluster of servers.
2. **Snowflake ID Generation:** Replace the MD5 Hash + Base62 approach with Twitter's Snowflake algorithm to generate mathematically unique, collision-free IDs at massive scale.
3. **Analytics & Metrics:** Publish redirect events to an Apache Kafka topic, which can be aggregated by ClickHouse to track "click counts", "geography", and "referrers" in real-time.
4. **Bloom Filters:** Implement a Bloom Filter in front of Redis. This prevents "Cache Penetration" attacks where a malicious user constantly requests non-existent short links to overwhelm the database.
5. **Custom Aliases & User Accounts:** Add Spring Security to allow users to register and request vanity URLs (e.g., `http://my.co/my-custom-name`).
