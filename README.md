# PriceWatch

![CI](https://github.com/GabrielO-dev/pricewatch/actions/workflows/ci.yml/badge.svg)

Backend application that monitors product prices in online stores and keeps price history.
Sends a Discord notification when a price drops to the alert target (once per alert).

> **Status:** v0.3 – price alerts: set a target price for a product and get a Discord notification when the price drops to it. Prices are checked automatically every 6 hours.

## Tech stack

- Java 25, Spring Boot 4.2 (Web MVC, Data JPA, Validation, Scheduling)
- Oracle Database Free (Docker)
- Flyway – database migrations
- springdoc-openapi – Swagger UI
- jsoup – HTML parsing (price extraction from schema.org and Open Graph tags)
- Discord webhooks – price drop notifications
- JUnit 5, MockMvc, Testcontainers – integration tests on a real Oracle instance
- GitHub Actions – CI on every pull request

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
DISCORD_WEBHOOK_URL=your-discord-webhook-url
```

`DISCORD_WEBHOOK_URL` is optional – when it is empty, notifications are only logged.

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
| `POST` | `/api/products/{id}/price-checks` | Check the current price, save it and evaluate alerts |
| `GET` | `/api/products/{id}/prices?days=30` | Price history with current and lowest price |
| `POST` | `/api/products/{productId}/alerts` | Create a price alert for a product |
| `GET` | `/api/products/{productId}/alerts` | List price alerts of a product (newest first) |
| `GET` | `/api/alerts/{id}` | Get a price alert |
| `DELETE` | `/api/alerts/{id}` | Cancel a price alert |

Errors are returned as [Problem Details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457): `400` validation, `404` not found, `409` duplicate, `422` price not found on page, `502` store page unavailable.

## Roadmap

- [x] **v0.1** – foundation: database, migrations, stores API, tests, CI
- [x] **v0.2** – price scraping, scheduled price checks and price history
- [x] **v0.3** – price alerts and Discord notifications
- [ ] **v0.4** – containerized application (Dockerfile, full docker compose), profiles, Actuator
- [ ] **v0.5** – better price extraction (JSON-LD, per-store selectors) and failure tracking