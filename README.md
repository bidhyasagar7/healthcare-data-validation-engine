# Enterprise Healthcare Data Validation Engine

[![CI](https://github.com/bidhyasagar7/healthcare-data-validation-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/bidhyasagar7/healthcare-data-validation-engine/actions/workflows/ci.yml)

An independent enterprise-style healthcare data processing platform demonstrating asynchronous batch processing, configurable business validation, duplicate detection, exception management, role-based security and operational audit tracking.

## Project Status

- Application implemented and built successfully.
- Docker Compose deployment verified locally.
- End-to-end batch processing verified.
- Frontend and backend integration verified.
- Core functional testing completed.
- GitHub Actions verification pending.

## Engineering Objectives

- Process healthcare datasets through asynchronous batch jobs.
- Separate data ingestion, validation and persistence responsibilities.
- Identify invalid and duplicate healthcare claim records.
- Provide operational visibility into batch execution.
- Support record-level exception review.
- Maintain audit history and enforce role-based access.

## Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java 21 |
| Backend | Spring Boot 3.5 |
| Frontend | Angular 20, TypeScript |
| Batch Processing | Spring Batch |
| Database | PostgreSQL 16 |
| Database Migration | Flyway |
| Security | Spring Security, BCrypt, RBAC |
| API Documentation | OpenAPI, Swagger |
| Monitoring | Spring Boot Actuator |
| Testing | JUnit 5 |
| Build Tools | Maven, npm |
| Containerization | Docker, Docker Compose |
| CI | GitHub Actions |

## System Architecture

```mermaid
flowchart TD
    A[Angular Operations Dashboard] --> B[REST API]
    B --> C[Spring Security]
    C --> D[Batch Job Orchestration]
    D --> E[Spring Batch Engine]
    E --> F[Item Reader]
    F --> G[Validation Processor]
    G --> H[Item Writer]
    H --> I[(PostgreSQL)]
    B --> I
    B --> J[Audit History]
    J --> I
    K[Flyway Migrations] --> I
```

## Architectural Design Decisions

### Modular Architecture

The application uses a modular backend rather than introducing unnecessary distributed service dependencies.

Batch orchestration, validation, persistence, security and API responsibilities are separated within the application.

### Asynchronous Batch Processing

CSV ingestion initiates a background batch job, allowing the application to track processing status independently of the initial upload request.

### Chunk-Oriented Processing

Spring Batch processes records in chunks of 100, providing controlled transaction boundaries and reducing the need to process an entire dataset within one transaction.

### Database Migration Management

Flyway manages application database schema changes through version-controlled migrations.

### Record-Level Validation

Invalid records are retained with validation error codes rather than silently discarded.

This supports exception investigation, review and operational reporting.

### Role-Based Access Control

The application provides two roles:

| Capability | Admin | Viewer |
|---|---|---|
| View batches | Yes | Yes |
| Inspect records | Yes | Yes |
| View audit history | Yes | Yes |
| Upload datasets | Yes | No |
| Review invalid records | Yes | No |

Passwords are encoded using BCrypt.

## Batch Processing Workflow

```mermaid
sequenceDiagram
    participant U as Administrator
    participant A as Angular Dashboard
    participant R as REST API
    participant B as Spring Batch
    participant V as Validation Engine
    participant D as PostgreSQL

    U->>A: Upload healthcare CSV
    A->>R: Submit dataset
    R->>D: Register upload
    R->>B: Launch batch job
    B->>V: Process records
    V->>V: Validate and detect duplicates
    V->>D: Persist validation results
    B->>D: Update batch status
    A->>R: Retrieve batch results
    R->>D: Query records
    R-->>A: Return validation results
    U->>A: Review invalid record
    A->>R: Submit review
    R->>D: Update review and audit history
```

## Core Features

### Data Ingestion

- CSV dataset upload.
- Asynchronous job execution.
- Batch status tracking.
- Configurable validation amount threshold.
- Batch-level processing statistics.

### Validation Engine

- Healthcare claim validation.
- Member identifier validation.
- Service date validation.
- Amount validation.
- Duplicate claim detection.
- Multiple validation errors per record.

### Operations Dashboard

- Recent batch history.
- Total, valid and invalid record counts.
- Record-level inspection.
- Status-based filtering.
- Pagination controls.
- Invalid record review.
- Audit history.

## Validation Error Codes

| Error Code | Description |
|---|---|
| INVALID_AMOUNT | Claim amount violates validation rules |
| DUPLICATE_CLAIM | Duplicate claim detected within the dataset |
| INVALID_MEMBER_ID | Missing or invalid member identifier |
| INVALID_DATE | Invalid service date |

## Getting Started

### Prerequisites

- Docker Desktop
- Docker Compose
- Git
- Java 21 and Maven for local backend development
- Node.js 22 for local frontend development

### Clone Repository

```bash
git clone https://github.com/bidhyasagar7/healthcare-data-validation-engine.git
cd healthcare-data-validation-engine
```

### Configure Environment Variables

Generate local development credentials:

```bash
{
  echo "DB_PASSWORD=$(openssl rand -hex 16)"
  echo "ADMIN_PASSWORD=$(openssl rand -hex 16)"
  echo "VIEWER_PASSWORD=$(openssl rand -hex 16)"
} > .env
```

Never commit the `.env` file.

### Build and Start

```bash
docker compose up --build -d
```

Verify container status:

```bash
docker compose ps
```

## Application Access

| Component | URL |
|---|---|
| Angular Dashboard | http://localhost:4201 |
| Backend API | http://localhost:8083 |
| Swagger UI | http://localhost:8083/swagger-ui/index.html |
| Health Endpoint | http://localhost:8083/actuator/health |

### Administrator Credentials

Username: `admin`

Retrieve the generated password locally:

```bash
grep '^ADMIN_PASSWORD=' .env
```

### Viewer Credentials

Username: `viewer`

```bash
grep '^VIEWER_PASSWORD=' .env
```

## End-to-End Functional Verification

The included synthetic healthcare dataset is located at:

```text
samples/claims.csv
```

Upload the dataset through the Angular dashboard.

Wait for the batch status to become COMPLETED.

### Verified Processing Results

| Metric | Result |
|---|---:|
| Total records | 5 |
| Valid records | 2 |
| Invalid records | 3 |
| Valid record percentage | 40% |
| Invalid record percentage | 60% |
| Batch status | COMPLETED |

The sample dataset was successfully processed twice during local functional testing.

### Verified Record-Level Results

| Claim | Status | Validation Result |
|---|---|---|
| C-001 | VALID | Passed validation |
| C-002 | INVALID | INVALID_AMOUNT |
| C-001 | INVALID | DUPLICATE_CLAIM |
| C-003 | INVALID | INVALID_MEMBER_ID, INVALID_DATE |
| C-004 | VALID | Passed validation |

These results demonstrate functional correctness for the included synthetic dataset. They are not scalability or performance benchmarks.

## REST API Verification

Load local credentials:

```bash
source .env
```

Retrieve batch records:

```bash
curl -i -u "admin:${ADMIN_PASSWORD}" \
'http://localhost:8083/api/uploads/1/rows?status=ALL&page=0'
```

Retrieve audit history:

```bash
curl -i -u "admin:${ADMIN_PASSWORD}" \
'http://localhost:8083/api/uploads/1/audit'
```

Both endpoints returned HTTP 200 during local testing.

Check application health:

```bash
curl http://localhost:8083/actuator/health
```

Verified response:

```json
{"status":"UP"}
```

## Testing

Run backend tests:

```bash
mvn -f backend/pom.xml verify
```

Build the frontend:

```bash
cd frontend
npm install
npm run build
```


## Troubleshooting

### Authentication Failure

The initial local deployment identified a missing Spring Security password encoder bean.

The configuration was corrected by registering a BCryptPasswordEncoder bean.

### Angular Record Display

An Angular view update issue was identified during local testing.

Explicit change detection was added after asynchronous API operations. Record inspection and audit history were subsequently verified.

### Rebuild Frontend

```bash
docker compose build --no-cache frontend
docker compose up -d --no-deps --force-recreate frontend
```

### Inspect Logs

```bash
docker compose logs --tail=100 backend
docker compose logs --tail=100 frontend
```

### Stop Application

```bash
docker compose down
```

Database volumes are retained.

## Security and Technical Limitations

- Passwords are encoded using BCrypt.
- Credentials are configured through environment variables.
- Sensitive environment files are excluded from version control.
- Application ports are bound to localhost.
- HTTP Basic authentication is intended for local demonstration.
- Production TLS and enterprise identity integration are not configured.
- Batch failure recovery requires further testing.
- Large-scale processing performance has not been benchmarked.
- No production deployment has been performed.
- The application has not been certified for HIPAA compliance.

## Future Enhancements

- OAuth2 and JWT authentication.
- Testcontainers integration testing.
- Automated batch restart and recovery tests.
- Parallel and partitioned batch processing.
- Externalized validation rule management.
- Record correction and reprocessing workflows.
- Kafka event integration.
- Redis caching where justified by performance measurements.
- Prometheus and Grafana monitoring.
- OpenTelemetry tracing.
- Kubernetes deployment.
- AWS cloud infrastructure.
- Large dataset performance benchmarking.

## Project Scope

This independent portfolio project demonstrates enterprise batch processing, healthcare data quality management, exception review and full-stack application engineering.

All healthcare records are synthetic. No real patient information, protected health information or proprietary employer code is included.

## Author

**Bidhya Sagar Paudel**

Full Stack Java Developer

- GitHub: https://github.com/bidhyasagar7
- LinkedIn: https://www.linkedin.com/in/bidhyasagarpaudel/