# URL Shortener Service

A Clean Architecture URL Shortener service built with Spring Boot, using MySQL for persistence and Redis for caching.

## 🚀 Quick Start

### Prerequisites

- **Java 25**: Ensure Java is installed (`java -version`)
- **Maven**: Included via Maven Wrapper (`./mvnw`)
- **MySQL**: Already installed locally and running (this project expects MySQL to be managed externally)
- **Docker**: For Redis (optional for dev/redis features)

### Start in 3 Steps

```bash
# 1. Start Redis (optional, recommended for caching)
docker-compose up -d redis

# 2. Create MySQL database (if not exists)
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS urlshortdb;"
mysql -u root -p -e "CREATE USER IF NOT EXISTS 'urlshort'@'localhost' IDENTIFIED BY 'changeme';"
mysql -u root -p -e "GRANT ALL PRIVILEGES ON urlshortdb.* TO 'urlshort'@'localhost';"

# 3. Run application (Flyway will run migrations automatically)
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Application will start on: `http://localhost:8080`

## 🔁 Database Migrations

This project uses Flyway for schema migrations. On startup (with the `mysql` profile) Flyway will apply migrations found under `classpath:db/migration`.

If you prefer to run migrations manually:

```bash
# Use the Flyway CLI or run via Maven
./mvnw flyway:migrate -Dflyway.user=root -Dflyway.password=changeme -Dflyway.url=jdbc:mysql://localhost:3306/urlshortdb
```

The initial migration creates:
- `shortened_urls` (with an `id` AUTO_INCREMENT primary key)
- `url_sequence` table used by the MySQL-backed sequence generator

## 📊 Available Profiles

| Profile | Database | Cache | Use Case |
|---------|----------|-------|----------|
| **mysql** | MySQL (local) | Redis (Docker) | Development with persistence |
| **dev** | In-memory (for lightweight local tests) | Simple | Quick testing |

### Profile Usage

```bash
# MySQL mode (recommended for development)
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql

# Lightweight dev mode (in-memory, no MySQL required)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## 🔧 Configuration

Edit `src/main/resources/application.yaml` or use environment variables:

```bash
# Environment variables
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=urlshortdb
export DB_USERNAME=urlshort
export DB_PASSWORD=changeme
export REDIS_HOST=localhost
export REDIS_PORT=6379
```

## 🐳 Docker Services

This repository includes a lightweight docker-compose that runs Redis only (MySQL is expected to be local/external):

```bash
# Start Redis
docker-compose up -d redis
```

If you prefer to run MySQL in Docker, add a MySQL service in `docker-compose.yml` or run a MySQL container manually and update `application.yaml` connection details.

### Redis (Caching)

Start Redis for caching and optional Redis-based ID generation:

```bash
# Start Redis
docker-compose up -d redis

# Stop Redis
docker-compose down

# View Redis logs
docker-compose logs -f redis

# Connect to Redis CLI
docker-compose exec redis redis-cli
```

## 🌐 API Usage

### Create Short URL

```bash
curl -X POST http://localhost:8080/api/url/urls \
  -H "Content-Type: application/json" \
  -d '{
    "originalUrl": "https://www.google.com"
  }'
```

Response:
```json
{
  "shortUrl": "http://localhost:8080/abc123",
  "shortCode": "abc123",
  "originalUrl": "https://www.google.com",
  "createdAt": "2026-02-02T10:30:00"
}
```

### Create with Custom Code

```bash
curl -X POST http://localhost:8080/api/url/urls \
  -H "Content-Type: application/json" \
  -d '{
    "originalUrl": "https://www.google.com",
    "customCode": "google"
  }'
```

### Create with Expiration

```bash
curl -X POST http://localhost:8080/api/url/urls \
  -H "Content-Type: application/json" \
  -d '{
    "originalUrl": "https://www.google.com",
    "expiresAt": "2026-12-31T23:59:59"
  }'
```

### Redirect to Original URL

```bash
# Follow redirect automatically
curl -L http://localhost:8080/abc123

# View redirect details
curl -v http://localhost:8080/abc123
```

### Get URL Details

```bash
curl http://localhost:8080/api/url/urls/abc123
```

## 🏗️ Architecture

### Clean Architecture Layers

```
┌─────────────────────────────────────────┐
│       Presentation Layer                │
│   - REST Controllers                    │
│   - DTOs & Validation                   │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│       Application Layer                 │
│   - Use Cases / Services                │
│   - Business Logic                      │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          Domain Layer                   │
│   - Entities                            │
│   - Repository Interfaces               │
│   - Domain Services                     │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│      Infrastructure Layer               │
│   - JPA Implementations                 │
│   - Redis Configuration                 │
│   - External Services                   │
└─────────────────────────────────────────┘
```

### Data Flow

```
HTTP Request → Controller → Service → Repository → Database
                                ↓
                            Redis Cache
```

## 🗄️ Database Schema

### Table: shortened_urls

| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key (auto-increment) |
| short_code | VARCHAR(20) | Unique short code |
| original_url | VARCHAR(2048) | Original long URL |
| created_at | TIMESTAMP | Creation timestamp |
| expires_at | TIMESTAMP | Expiration timestamp (nullable) |
| click_count | BIGINT | Number of redirects |
| last_accessed_at | TIMESTAMP | Last access time |
| is_active | BOOLEAN | Active status flag |

**Indexes:**
- `idx_short_code`: Unique index on short_code (primary lookup)
- `idx_original_url`: Index on original_url (duplicate detection)
- `idx_created_at`: Index on created_at (time-based queries)
- `idx_active_clicks`: Composite index (is_active, click_count DESC)
- `idx_expires_at`: Index on expires_at (cleanup jobs)

## 🧪 Testing

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test

```bash
./mvnw test -Dtest=UrlShortenerControllerIntegrationTest
```

### Run with Coverage

```bash
./mvnw clean test jacoco:report
```

## 🔨 Build & Deploy

### Build JAR

```bash
./mvnw clean package
```

### Run JAR

```bash
java -jar target/urlshort-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql
```

### Skip Tests

```bash
./mvnw clean package -DskipTests
```

## ⚡ Performance Features

- **Connection Pooling**: HikariCP with 20 connections (dev) / 100 (prod)
- **Redis Caching**: 1-hour TTL for frequently accessed URLs
- **Batch Operations**: Hibernate batch size of 20
- **Optimized Indexes**: Fast lookups on all common query patterns
- **Base62 Encoding**: Compact and URL-safe short codes

### Expected Performance

- **Redirects**: ~1000-2000 req/s (with Redis cache)
- **Creates**: ~200-500 req/s
- **Cache Hit**: < 1ms
- **Cache Miss**: ~10-20ms (DB query + cache update)

## 🐛 Troubleshooting

### Application Won't Start

**Check Java version:**
```bash
java -version  # Should be Java 25
```

**Check MySQL is running:**
```bash
mysql -u root -p -e "SELECT 1;"
```

**Check Redis (if using):**
```bash
docker-compose ps
```

### Database Connection Issues

**Verify credentials in application.yaml:**
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/urlshortdb
    username: urlshort
    password: changeme
```

**Test MySQL connection:**
```bash
mysql -u urlshort -pchangeme urlshortdb -e "SHOW TABLES;"
```

**Check if database exists:**
```bash
mysql -u root -p -e "SHOW DATABASES LIKE 'urlshortdb';"
```

### Port Already in Use

**Error:** `Port 8080 is already in use`

**Solution:** Run on different port:
```bash
./mvnw spring-boot:run -Dserver.port=9090
```

### Redis Connection Issues

**Check if Redis is running:**
```bash
docker-compose ps redis
```

**Test Redis connection:**
```bash
docker-compose exec redis redis-cli ping
# Should return: PONG
```

**Restart Redis:**
```bash
./startup.sh restart
```

## 🔍 Useful Commands

### Service Management

```bash
./startup.sh start      # Start Redis
./startup.sh stop       # Stop services
./startup.sh restart    # Restart services
./startup.sh status     # Check status
./startup.sh logs       # View logs
./startup.sh clean      # Remove all data (⚠️)
```

### Database Operations

```bash
# Connect to MySQL
mysql -u urlshort -pchangeme urlshortdb

# View all shortened URLs
mysql -u urlshort -pchangeme urlshortdb \
  -e "SELECT short_code, original_url, click_count FROM shortened_urls LIMIT 10;"

# View most popular URLs
mysql -u urlshort -pchangeme urlshortdb \
  -e "SELECT short_code, original_url, click_count FROM shortened_urls ORDER BY click_count DESC LIMIT 10;"

# Count total URLs
mysql -u urlshort -pchangeme urlshortdb \
  -e "SELECT COUNT(*) as total FROM shortened_urls;"
```

### Redis Operations

```bash
# Connect to Redis CLI
docker-compose exec redis redis-cli

# View all cached keys
docker-compose exec redis redis-cli KEYS "urlshort:*"

# Get cached URL
docker-compose exec redis redis-cli GET "urlshort:abc123"

# Clear cache
docker-compose exec redis redis-cli FLUSHALL

# Check memory usage
docker-compose exec redis redis-cli INFO memory
```

### Maven Operations

```bash
# Build project
./mvnw clean package

# Run tests
./mvnw test

# Update dependencies
./mvnw versions:display-dependency-updates

# Display dependency tree
./mvnw dependency:tree
```

## 📚 Project Structure

```
urlshort/
├── src/
│   ├── main/
│   │   ├── java/com/urlshort/urlshort/
│   │   │   ├── UrlshortApplication.java
│   │   │   ├── presentation/          # Controllers & DTOs
│   │   │   ├── application/           # Services & Use Cases
│   │   │   ├── domain/                # Entities & Repositories
│   │   │   └── infrastructure/        # JPA, Redis Config
│   │   └── resources/
│   │       ├── application.yaml       # Configuration
│   │       ├── db-setup-mysql.sql     # MySQL schema
│   │       └── db-setup.sql           # PostgreSQL schema
│   └── test/
├── docker-compose.yml                 # Redis configuration
├── startup.sh                         # Service management script
├── pom.xml                            # Maven dependencies
└── README.md                          # This file
```

## 🔒 Security Considerations

### Development (Current)
- ⚠️ Default passwords in use
- ⚠️ Debug logging enabled
- ⚠️ H2 console accessible

### For Production
- 🔐 Change all default passwords
- 🔐 Use environment variables for secrets
- 🔐 Enable SSL/TLS for database connections
- 🔐 Set `ddl-auto: validate` (not update)
- 🔐 Disable H2 console
- 🔐 Enable Redis authentication
- 🔐 Use HTTPS for all endpoints
- 🔐 Implement rate limiting
- 🔐 Add authentication/authorization

## 📈 Scalability

### Horizontal Scaling

The application is designed to be stateless and can be scaled horizontally:

1. **Use Redis for ID generation** (not in-memory)
2. **Deploy multiple instances** behind a load balancer
3. **Use database connection pooling**
4. **Enable Redis cluster** for high availability

### Configuration for Scale

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 100
      minimum-idle: 20
  data:
    redis:
      cluster:
        nodes: redis1:6379,redis2:6379,redis3:6379
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License.

## 🆘 Support

For issues or questions:
1. Check the Troubleshooting section above
2. Review configuration in `application.yaml`
3. Check logs: `./startup.sh logs`
4. Verify setup: `./verify-setup.sh` (if available)

## 🎯 Common Tasks

### Switch Between Profiles

```bash
# MySQL with Redis
./startup.sh start
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql

# Lightweight dev mode (in-memory, no MySQL required)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Monitor Application

```bash
# Check Redis cache hit rate
docker-compose exec redis redis-cli INFO stats

# Check database connections
mysql -u urlshort -pchangeme urlshortdb -e "SHOW PROCESSLIST;"

# View application logs
tail -f logs/spring.log  # if configured
```

### Backup and Restore

```bash
# Backup MySQL database
mysqldump -u urlshort -pchangeme urlshortdb > backup.sql

# Restore MySQL database
mysql -u urlshort -pchangeme urlshortdb < backup.sql

# Backup Redis data
docker-compose exec redis redis-cli BGSAVE
docker cp urlshort-redis:/data/dump.rdb redis-backup.rdb
```

---

**Happy coding!** 🚀

For more details on specific components, check the source code documentation.

Unlike `TestRestTemplate`, which is often auto-configured, we manually instantiated `RestClient` to ensure full control over the base URL and configuration within the test context.

```java
@LocalServerPort
private int port;

private RestClient restClient;

@BeforeEach
void setUp() {
    // Manually build RestClient with the random server port
    restClient = RestClient.builder()
            .baseUrl("http://localhost:" + port + "/api/url/urls")
            .build();
}
```

#### 2. Making Requests (Fluent API)

`RestClient` uses a fluent API builder pattern.

**POST Request Example:**

```java
CreateShortUrlRequest request = new CreateShortUrlRequest();
// ... set properties ...

ResponseEntity<ShortUrlResponse> response = restClient.post()
        .body(request)
        .retrieve()
        .toEntity(ShortUrlResponse.class);
```

#### 3. Handling Error Responses (4xx/5xx)

By default, `RestClient` throws exceptions for 4xx and 5xx status codes. To replicate `TestRestTemplate`'s behavior (which returns a `ResponseEntity` even for errors), we used `.onStatus()` to suppress the default exception handling.

**Example: Testing Bad Request (400)**

```java
ResponseEntity<String> response = restClient.post()
        .contentType(MediaType.APPLICATION_JSON)
        .body(payload)
        .retrieve()
        // IMPORTANT: Suppress exceptions for 4xx errors to assert on the status code
        .onStatus(HttpStatusCode::is4xxClientError, (req, resp) -> {
            // Do nothing: allows the response to be returned as a ResponseEntity
        })
        .toEntity(String.class);

// Now we can assert on the status code
assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
```

### Why `RestClient`?

-   **Modern API**: Aligned with the functional style of `WebClient` but synchronous.
-   **Flexibility**: Easier to configure headers, interceptors, and error handlers per request.
-   **Future-Proof**: Recommended replacement for the legacy `RestTemplate` in many scenarios.

---

## 🚀 Running Tests

To execute the tests and verify the fixes:

```bash
./mvnw test
```
