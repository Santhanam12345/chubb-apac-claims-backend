# Chubb APAC Claims Platform — Backend

A Java 17 / Spring Boot backend starter for the Chubb APAC claims assessment.

## Included

- Claim submission and claimant claim tracking
- Motor and property claim types
- Market and currency fields
- Officer assignment
- Review, request-information, claimant-response, approve, reject and settle workflow
- Claim status history and comments
- Manager dashboard with workload and indicative exposure
- H2 in-memory database and demo data
- Validation, central exception handling and Swagger UI

## Requirements

- JDK 17+
- Maven 3.8+

## Run locally

From the project root:

```bash
mvn spring-boot:run
```

The service starts at `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:claimsdb`
- Username: `sa`
- Password: leave blank

H2 is in-memory. Data is reset when the application restarts.

## Example API calls

### Submit a claim

```bash
curl -X POST http://localhost:8080/api/claims \
  -H "Content-Type: application/json" \
  -d '{
    "claimantId": 2001,
    "claimType": "MOTOR",
    "market": "SG",
    "currency": "SGD",
    "incidentDate": "2026-11-25",
    "description": "Vehicle collision at a junction",
    "estimatedLoss": 8500.00
  }'
```

### List claims

```bash
curl "http://localhost:8080/api/claims"
curl "http://localhost:8080/api/claims?claimantId=1001"
curl "http://localhost:8080/api/claims?officerId=501"
```

### Track claim

```bash
curl http://localhost:8080/api/claims/track/CH-REPLACE_ME
```

### Assign claim

```bash
curl -X POST http://localhost:8080/api/claims/1/assign \
  -H "Content-Type: application/json" \
  -d '{"officerId":501,"managerId":900}'
```

### Start review

```bash
curl -X POST http://localhost:8080/api/claims/1/start-review \
  -H "Content-Type: application/json" \
  -d '{"actorId":501,"comment":"Initial review started"}'
```

### Request more information

```bash
curl -X POST http://localhost:8080/api/claims/1/request-info \
  -H "Content-Type: application/json" \
  -d '{"actorId":501,"comment":"Please provide the repair quotation"}'
```

### Provide additional information

```bash
curl -X POST http://localhost:8080/api/claims/1/provide-info \
  -H "Content-Type: application/json" \
  -d '{"claimantId":1001,"message":"Repair quotation uploaded"}'
```

### Approve

```bash
curl -X POST http://localhost:8080/api/claims/1/approve \
  -H "Content-Type: application/json" \
  -d '{"officerId":501,"reason":"Assessment completed","approvedAmount":7500.00}'
```

### Reject

```bash
curl -X POST http://localhost:8080/api/claims/1/reject \
  -H "Content-Type: application/json" \
  -d '{"officerId":501,"reason":"Claim is outside policy coverage"}'
```

### Settle

```bash
curl -X POST http://localhost:8080/api/claims/1/settle \
  -H "Content-Type: application/json" \
  -d '{"actorId":501,"comment":"Payment settlement confirmed"}'
```

### Manager dashboard

```bash
curl http://localhost:8080/api/dashboard/manager
```

## Workflow

`SUBMITTED -> ASSIGNED -> UNDER_REVIEW`

From `UNDER_REVIEW`:
- `MORE_INFO_REQUIRED -> UNDER_REVIEW`
- `APPROVED -> SETTLED`
- `REJECTED` (terminal)

The service enforces these transitions.

## Architecture decisions and assessment limitations

- A modular monolith is used to keep the assessment runnable and understandable within the timebox. Modules can be extracted later if scale or team ownership justifies it.
- REST is used for immediate user commands and queries. Kafka is intentionally excluded from this first version.
- H2 is selected for zero-install local execution. PostgreSQL should be used for production.
- The demo dashboard sums exposure values without currency conversion. A real six-market dashboard must group exposure by currency or convert using an approved FX source and valuation timestamp.
- IDs are used as demo actor identities. This is not authentication or authorization. Add OIDC/JWT, role checks, ownership checks and audit actor derived from the authenticated principal before production.
- Claim document metadata/storage, policy coverage validation, fraud checks, payment integration, SLA timers and concurrency controls are future work.
- The approval amount validation is intentionally simplified for the demo; real settlement authority and policy limits need domain rules.
- No real personal data should be entered into the demo.

## Suggested next improvements

1. Add security with claimant/officer/manager roles.
2. Add pageable/filterable claim search.
3. Add optimistic locking and idempotency for commands.
4. Add integration tests for every valid and invalid workflow transition.
5. Add PostgreSQL profile and Flyway migrations.
6. Add Angular claimant, officer and manager experiences.
