# Installation & Setup Guide

## Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- Git

## 1. Clone the Repository

```bash
git clone https://github.com/Gorbokonyk/techstars-scraper.git
cd techstars-scraper
```
# H2 console (http://localhost:8080/h2-console), db name - jdbc:h2:mem:techstars_jobs


## 3. Configure the Application

Edit `src/main/resources/application.properties`:


Optional settings:
```properties
# Scrape every 2 min (cron)
scraper.schedule.cron=0 */2 * * * *

# Thread pool for parallel detail-page fetching
scraper.thread-pool-size=5

# Delay between requests in milliseconds (be polite to the server)
scraper.request-delay-ms=1000

# Server port
server.port=8080
```

## 4. Build the Application

```bash
mvn clean package -DskipTests
```

## 5. Run the Application

```bash
java -jar target/scraper-1.0.0.jar
```

Or with Maven directly:
```bash
mvn spring-boot:run
```

The app will:
1. Start on port 8080
2. Automatically create the DB schema (via `spring.jpa.hibernate.ddl-auto=update`)
3. Run an initial scrape 10 seconds after startup
4. Schedule subsequent scrapes every 6 hours

## 6. Verify the Application

```bash

# View scraped jobs
curl http://localhost:8080/api/v1/jobs

# Trigger manual scrape
curl -X POST http://localhost:8080/api/v1/scraper/run
```

## Database Schema (auto-generated)

```sql
-- Main jobs table
CREATE TABLE jobs (
    id BIGSERIAL PRIMARY KEY,
    external_id VARCHAR UNIQUE NOT NULL,
    title VARCHAR NOT NULL,
    company_name VARCHAR,
    location VARCHAR,
    description TEXT,
    job_url VARCHAR,
    industry VARCHAR,
    posted_at VARCHAR,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Tags (one-to-many)
CREATE TABLE job_tags (
    job_id BIGINT REFERENCES jobs(id),
    tag VARCHAR
);
```


