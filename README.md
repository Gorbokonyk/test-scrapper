# Techstars Job Scraper

A Spring Boot application that scrapes job listings from [jobs.techstars.com](https://jobs.techstars.com/jobs) and exposes them via a REST API with filtering support.

## Features

- **Web scraping** with jsoup from jobs.techstars.com
- **Multithreaded** detail-page enrichment (configurable thread pool)
- **Scheduled updates** every 6 hours (configurable)
- **REST API** with filtering by title, company, location, tag, job function, remote status
- **H2 Console** persistence via Spring Data JPA / Hibernate
- **Paginated responses** with sorting

## Tech Stack

- Java 17
- Spring Boot 3.2
- jsoup (web scraping)
- Spring Data JPA + Hibernate
- H2 DB
- Maven
- Lombok

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/jobs` | List jobs with filters |
| GET | `/api/v1/jobs/{id}` | Get job by ID |
| POST | `/api/v1/scraper/run` | Manually trigger scrape |


### Query Parameters for `/api/v1/jobs`

| Param | Type | Description | Example |
|-------|------|-------------|---------|
| `title` | string | Filter by job title (partial match) | `engineer` |
| `company` | string | Filter by company name | `stripe` |
| `location` | string | Filter by location | `new york` |
| `tag` | string | Filter by tag (exact match) | `Machine Learning` |
| `page` | int | Page number (0-based) | `0` |
| `size` | int | Page size (max 100) | `20` |
| `sortBy` | string | Sort field | `createdAt` |
| `sortDir` | string | `asc` or `desc` | `desc` |

### Example Requests

```bash
# All jobs
curl http://localhost:8080/api/v1/jobs

# Trigger manual scrape
curl -X POST http://localhost:8080/api/v1/scraper/run
```

## Project Structure

```
src/
├── main/java/com/techstars/scraper/
│   ├── config/          # Exception handler
│   ├── controller/      # REST API (JobController)
│   ├── dto/             # DTOs and Mapper
│   ├── entity/          # JPA entity (Job)
│   ├── repository/      # Spring Data repository
│   ├── scheduler/       # Scheduled scraping
│   └── service/         # Business logic + scraper
└── main/resources/
    └── application.properties
```
