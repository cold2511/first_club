# FirstClub Membership Program

A production-style Java backend for a tiered membership subscription system, built as the FirstClub assignment solution.

## Highlights

- **Separation of concerns**: Plan (billing cycle) vs Tier (benefits level) are modeled independently
- **Configurable tiers & benefits** via `application.yml` — no code changes needed to tweak perks
- **Composable tier eligibility** based on order count, monthly order value, and user cohort
- **Concurrency-safe subscriptions** using per-user `ReentrantLock` + JPA optimistic locking (`@Version`)
- **Auto tier upgrade** when order activity makes a user eligible for a higher tier
- **Swagger UI** for interactive API exploration

## Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Data JPA + H2 (in-memory)
- Spring Validation
- springdoc-openapi

## Quick Start

```bash
# Build and test
mvn clean test

# Run the application
mvn spring-boot:run
```

App starts at `http://localhost:8080`

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:membership`)

## Demo Users (pre-seeded)

| User ID   | Name         | Cohort   |
|-----------|--------------|----------|
| user-001  | Alice Sharma | NEW_USER |
| user-002  | Bob Mehta    | LOYAL    |
| user-003  | Carol VIP    | VIP      |

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/membership/plans` | List membership plans (Monthly/Quarterly/Yearly) |
| GET | `/api/v1/membership/tiers` | List tiers with configurable benefits & eligibility |
| POST | `/api/v1/users` | Create a user |
| POST | `/api/v1/users/{userId}/membership/subscribe` | Subscribe to plan + tier |
| PUT | `/api/v1/users/{userId}/membership/upgrade` | Upgrade tier |
| PUT | `/api/v1/users/{userId}/membership/downgrade` | Downgrade tier |
| DELETE | `/api/v1/users/{userId}/membership` | Cancel subscription |
| GET | `/api/v1/users/{userId}/membership/status` | Current membership, expiry, eligible tiers |
| POST | `/api/v1/users/{userId}/orders` | Place order (triggers tier re-evaluation) |

## Demo Flow

```bash
# 1. View plans and tiers
curl http://localhost:8080/api/v1/membership/plans
curl http://localhost:8080/api/v1/membership/tiers

# 2. Subscribe user-003 to Yearly Platinum
curl -X POST http://localhost:8080/api/v1/users/user-003/membership/subscribe \
  -H "Content-Type: application/json" \
  -d '{"planCode":"YEARLY","tierCode":"PLATINUM"}'

# 3. Check membership status
curl http://localhost:8080/api/v1/users/user-003/membership/status

# 4. Place orders to trigger tier evaluation for user-001
curl -X POST http://localhost:8080/api/v1/users/user-001/orders \
  -H "Content-Type: application/json" \
  -d '{"orderReference":"ORD-001","amount":600.00}'

# 5. Upgrade tier manually
curl -X PUT http://localhost:8080/api/v1/users/user-002/membership/upgrade \
  -H "Content-Type: application/json" \
  -d '{"tierCode":"GOLD"}'

# 6. Cancel membership
curl -X DELETE http://localhost:8080/api/v1/users/user-003/membership
```

## Architecture

```
controller/     REST API layer
service/        Business logic (subscription lifecycle, orders)
domain/
  entity/       JPA entities (User, Membership, Order)
  eligibility/  Tier evaluation engine
  repository/   Data access
config/         YAML-driven plan/tier configuration
mapper/         Entity ↔ DTO mapping
dto/            Request/response contracts
exception/      Domain errors + global handler
```

### Tier Eligibility

Each tier defines eligibility in YAML:

```yaml
eligibility:
  min-orders: 5
  min-monthly-order-value: 2000
  allowed-cohorts: [DEFAULT, LOYAL, NEW_USER]
```

`TierEligibilityEvaluator` picks the highest rank tier where **all three** criteria pass.

### Concurrency Design

- **Per-user locks** prevent race conditions on subscribe/cancel/tier changes
- **Optimistic locking** on `UserEntity` and `MembershipEntity` catches concurrent DB writes
- Read paths use `@Transactional(readOnly = true)` where appropriate

## Configuration

Edit `src/main/resources/application.yml` under the `membership:` key to change:

- Plan pricing and duration
- Tier benefits (free delivery thresholds, discount %, early access hours, etc.)
- Eligibility thresholds per tier

## Assumptions

- `userId` in API paths maps to `externalId` (business identifier)
- Tier downgrades are allowed to any lower tier (not below Silver)
- Auto-upgrade only moves tiers up, never down
- Membership expiry is computed from plan duration at subscription time
