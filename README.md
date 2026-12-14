# Personal Finance Management API

A Java 17 and Spring Boot REST API for tracking income and expenses, querying transaction history, and calculating monthly financial summaries.

## Features

- Create, read, update and delete transactions.
- Filter by type, category or date range.
- Calculate monthly income, expenses, balance and remaining budget.
- Validate request data and return structured HTTP errors.
- Use BigDecimal for monetary calculations.
- Run automated unit and HTTP/database integration tests in GitHub Actions.

## Technology stack

Java 17 · Spring Boot · Spring MVC · Spring Data JPA · H2 SQL · Maven · JUnit · Mockito · GitHub Actions

## Architecture

HTTP client → REST controller → transaction service → JPA repository → H2 database.
The finance controller calculates summary totals from the service's date-filtered records.

## Getting started

Install JDK 17 (or a compatible later version) and Maven 3.6.3 or later.

```bash
mvn clean verify
mvn spring-boot:run
```

The API listens on `http://127.0.0.1:8080` by default. H2 is an in-memory database; records are lost on restart. No external database setup is required.

## API reference

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/transactions` | Create transaction |
| GET | `/api/transactions` | List transactions |
| GET | `/api/transactions/{id}` | Read transaction |
| PUT | `/api/transactions/{id}` | Update transaction |
| DELETE | `/api/transactions/{id}` | Delete transaction |
| GET | `/api/transactions/type/{type}` | Filter by INCOME or EXPENSE |
| GET | `/api/transactions/category/{category}` | Filter by category |
| GET | `/api/transactions/date-range?startDate=2026-12-01&endDate=2026-12-31` | Filter by date |
| GET | `/api/finance/summary?month=2026-12&budget=500` | Monthly summary; budget is optional |

### Example transaction

Send the following JSON with a POST request to `/api/transactions` using Postman or another HTTP client, with `Content-Type: application/json`:

```json
{
  "description": "Supermarket",
  "amount": 50.00,
  "date": "2026-12-14",
  "category": "Groceries",
  "type": "EXPENSE"
}
```

Amounts must be positive, with at most two decimal places. The type determines whether a transaction is income or expense. All amounts are assumed to use a single consistent currency.

## Testing

```bash
mvn test
```

The suite includes service and summary unit tests using Mockito, plus HTTP/database integration tests using Spring Boot and H2. The GitHub Actions workflow runs `mvn clean verify` on pushes and pull requests to main. Check the Actions tab for actual results.

## Limitations

This is an educational, local-only prototype. It does not implement authentication, authorization, multiple users, persistent storage, currency conversion or production security. Do not enter real financial or sensitive personal information or expose the application publicly.

## License

MIT — see LICENSE.
