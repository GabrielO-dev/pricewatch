# PriceWatch

![CI](https://github.com/GabrielO-dev/pricewatch/actions/workflows/ci.yml/badge.svg)

Backend application that monitors product prices in online stores and notifies when a price drops below a target.

> **Status:** v0.2 – prices: price scraping, scheduled checks every 6 hours and price history. Price alerts are coming in v0.3.

## Tech stack

- Java 25, Spring Boot 4.2 (Web MVC, Data JPA, Validation)
- Oracle Database Free (Docker)
- Flyway – database migrations
- springdoc-openapi – Swagger UI
- JUnit 5, MockMvc, Testcontainers – integration tests on a real Oracle instance
- GitHub Actions – CI on every pull request
- jsoup – HTML parsing (price extraction from schema.org and Open Graph tags)

## Getting started

### Prerequisites
- JDK 25
- Docker (on macOS e.g. Colima or Docker Desktop)

### Configuration
Create a `.env` file in the project root (it is git-ignored):

```properties
ORACLE_PASSWORD=your-admin-password
DB_USERNAME=pricewatch
DB_PASSWORD=your-app-password
DISCORD_WEBHOOK_URL=discord-webhook-url-for-price-alerts
```

### Run
```bash
docker compose up -d          # start Oracle (first start takes ~1 min)
./mvnw spring-boot:run        # start the app, Flyway creates the schema
```

API documentation: http://localhost:8080/swagger-ui.html

### Test
```bash
./mvnw verify                 # requires a running Docker engine
```

## API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/stores` | Add a store |
| `GET` | `/api/stores` | List stores |
| `GET` | `/api/stores/{id}` | Get a store by id |
| `POST` | `/api/products` | Add a product to a store |
| `GET` | `/api/products` | List active products |
| `GET` | `/api/products/{id}` | Get a product by id |
| `DELETE` | `/api/products/{id}` | Deactivate a product |
| `POST` | `/api/products/{id}/price-checks` | Check the current price and save it |
| `GET` | `/api/products/{id}/prices?days=30` | Price history with current and lowest price |

Errors are returned as [Problem Details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457): `400` validation, `404` not found, `409` duplicate.

## Roadmap

- [x] **v0.1** – foundation: database, migrations, stores API, tests, CI
- [x] **v0.2** – price scraping, scheduled price checks and price history
- [ ] **v0.3** – price alerts and Discord notifications
- [ ] **v0.4** – containerized application (Dockerfile, full docker compose)