# Expense Service

Spring Boot (Java 21) expense service for the Expense Tracker project.
It consumes expense events from Kafka and exposes CRUD endpoints backed by PostgreSQL.

## Stack
- Spring Boot 3.5.7, Java 21, Gradle
- PostgreSQL (`expenseservice` database)
- Kafka consumer topic: `expense_service`

## API
- `POST /expense/v1/addExpense`  (body: ExpenseDto JSON; optional `X-User-Id` header)
- `GET  /expense/v1/getExpense?user_id=<userId>`
- `PUT  /expense/v1/updateExpense` (body must include `user_id` and `external_id`)

### ExpenseDto (JSON)
```json
{
  "external_id": "optional-uuid",
  "amount": 294.99,
  "user_id": "user-123",
  "merchant": "TW Coffee Kora",
  "currency": "INR",
  "created_at": "2026-12-27T10:00:00.000+00:00"
}
```

## Kafka
Consumes JSON messages from topic `expense_service` (key = user id, value = ExpenseDto JSON) and persists them to the `expenseservice` DB.

## Run locally
1. Create DB: `expenseservice` in PostgreSQL.
2. Copy `.env.example` to `.env` and set `DB_PASSWORD`.
3. Run:
```powershell
.\gradlew.bat bootRun
```

## Test
```powershell
.\gradlew.bat clean test
```

## Config (env)
See `.env.example` (`DB_HOST/DB_PORT/DB_NAME/DB_USERNAME/DB_PASSWORD`, `KAFKA_HOST/KAFKA_PORT/KAFKA_TOPIC_EXPENSE`, `SERVER_PORT`).
