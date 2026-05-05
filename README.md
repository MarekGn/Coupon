# Empik Coupon Service
## Run

Prerequisites: Java 21, Docker.

```bash
docker compose up -d              # starts Postgres on :5432
./mvnw spring-boot:run            # starts the service on :8080
```

Tests:

```bash
./mvnw test                       #  uses testcontainers
```

## API

### Create a coupon

```bash
curl -i -X POST http://localhost:8080/api/v1/coupons \
  -H 'Content-Type: application/json' \
  -d '{"code":"wiosna-2026","maxUsage":100,"country":"PL"}'
```

Response: `201 Created`.

### Redeem a coupon

```bash
curl -i -X POST http://localhost:8080/api/v1/coupons/redeem \
  -H 'Content-Type: application/json' \
  -H 'X-Forwarded-For: 83.0.0.1' \
  -d '{"code":"wiosna-2026","userId":"00000000-0000-0000-0000-000000000001"}'
```

Response: `200 OK`.