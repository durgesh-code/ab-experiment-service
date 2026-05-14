# A/B Experiment Service

A production-quality, backend-controlled A/B experimentation system built with Java 25 and Spring Boot 3.x.

## Project Overview

This service provides deterministic, stateless user assignment to experiment variants via a REST API. The same user will **always** receive the same variant — across repeated requests, application restarts, and Docker container restarts.

### Why Deterministic Hashing?

Traditional A/B testing systems often rely on databases, sticky sessions, or in-memory state to track user assignments. This approach:

- **Introduces statefulness** — requiring databases, Redis, or session stores
- **Breaks on restarts** — in-memory assignments are lost
- **Scales poorly** — sticky sessions limit load balancer flexibility

Instead, this service uses **MurmurHash3** to deterministically map `(user_id, experiment_name)` pairs to a bucket (0–99). The bucket is then resolved to a variant based on preconfigured ranges. This means:

- ✅ **No database required** — assignments are computed, not stored
- ✅ **Stateless** — any instance can handle any request
- ✅ **Restart-safe** — same inputs always produce the same outputs
- ✅ **Horizontally scalable** — add instances without coordination

## Architecture

```
HTTP Request
    ↓
ExperimentController     ← Validates input, delegates to service
    ↓
ExperimentService        ← Orchestrates assignment flow
    ↓
BucketResolver           ← Computes hash → bucket (0-99)
    ↓
VariantResolver          ← Maps bucket → variant name
    ↓
ExperimentConfig         ← Response DTO
    ↓
JSON Response
```

### Layered Package Structure

```
src/main/java/com/durgesh/experiment/ab_experiment_service/
 ├── controller/          ← REST endpoints, input validation
 ├── service/             ← Business logic orchestration
 ├── hashing/             ← MurmurHash3 wrapper
 ├── resolver/            ← Bucket and variant resolution
 ├── config/              ← Experiment definitions, YAML loader
 ├── model/               ← Domain models and DTOs
 ├── exception/           ← Global exception handling
 └── AbExperimentServiceApplication.java
```

## Assignment Algorithm

1. **Concatenate**: `userId + experimentName` (e.g., `"123homepage-redesign"`)
2. **Hash**: Apply MurmurHash3 (32-bit fixed) to get an integer
3. **Bucket**: `abs(hash % 100)` → value in range [0, 99]
4. **Resolve**: Map bucket to variant based on configured ranges

Example configuration:
- Variant A: buckets 0–49 (50%)
- Variant B: buckets 50–99 (50%)

## Build Instructions

### Prerequisites

- Java 25 JDK
- Maven 3.8+
- Docker (optional, for containerized run)

### Build

```bash
# Download dependencies and compile
./mvnw clean compile

# Run tests
./mvnw test

# Package as JAR
./mvnw clean package
```

## Run Instructions

### Local (Maven)

```bash
./mvnw spring-boot:run
```

The application starts on port `8080`.

### Docker

```bash
# Build the image
docker build -t experiment-service .

# Run the container
docker run -p 8080:8080 experiment-service
```

### Docker Compose

```bash
docker-compose up
```

## API Usage

### Endpoint

```
GET /experiment?user_id=<userId>&experiment=<experimentName>
```

### Parameters

| Parameter    | Required | Description                          | Default              |
|-------------|----------|--------------------------------------|----------------------|
| `user_id`   | Yes      | Unique user identifier               | —                    |
| `experiment`| No       | Experiment name                      | `homepage-redesign`  |

### Example Requests

```bash
# Basic request
curl "http://localhost:8080/experiment?user_id=123"

# Specify experiment
curl "http://localhost:8080/experiment?user_id=123&experiment=homepage-redesign"
```

### Example Response

```json
{
  "experiment": "homepage-redesign",
  "user_id": "123",
  "variant": "A",
  "config": {
    "buttonColor": "blue",
    "showBanner": false
  }
}
```

### HTTP Status Codes

| Code | Description                          |
|------|--------------------------------------|
| 200  | Successful assignment                |
| 400  | Missing or empty `user_id` parameter |
| 500  | Internal server error                |

### Error Response Example

```json
{
  "timestamp": "2026-05-13T17:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "user_id is required"
}
```

## Configuration

Experiment definitions are stored in `application.yml`:

```yaml
experiments:
  homepage-redesign:
    description: "Homepage redesign A/B test"
    variants:
      A:
        start: 0
        end: 49
        config:
          buttonColor: blue
          showBanner: false
      B:
        start: 50
        end: 99
        config:
          buttonColor: green
          showBanner: true
```

### Adding a New Experiment

1. Add a new entry under `experiments` in `application.yml`
2. Define variants with non-overlapping bucket ranges (0–99)
3. Each variant includes a `config` map for feature flags/parameters
4. Restart the service — no code changes needed

### Adding a New Variant to an Existing Experiment

1. Add the variant with its bucket range in `application.yml`
2. Ensure ranges don't overlap (or the first match wins)
3. Restart the service

## Deterministic Guarantee

The system guarantees identical assignments across:

- **Repeated requests** — same hash, same bucket, same variant
- **Application restarts** — no in-memory state, pure computation
- **Docker restarts** — container lifecycle doesn't affect hashing
- **Multiple instances** — stateless, no shared state needed

This is achieved by:
1. Using **MurmurHash3** (not `String.hashCode()`, which varies by JVM)
2. Using **only the user ID and experiment name** as inputs (no timestamps, no randomness)
3. **No mutable state** — the service is purely functional

## Tradeoffs and Future Improvements

### Current Tradeoffs

- **No dynamic reconfiguration** — experiments require a restart to change
- **No user override** — users can't be force-assigned to a variant
- **No tracking/analytics** — assignments are computed but not recorded
- **Single experiment focus** — the API returns one experiment at a time

### Potential Improvements

- **Add a database** (PostgreSQL) to track assignments and enable analytics
- **Admin API** to create/update experiments without restarts
- **User override endpoint** for QA and marketing forcing
- **Multiple experiment support** — return all active experiments for a user
- **Weight-based traffic splitting** instead of fixed bucket ranges
- **Cache layer** (Caffeine) for frequently accessed configs
- **Health check endpoint** (`/actuator/health` via Spring Boot Actuator)
- **Metrics** (Micrometer) for assignment distribution monitoring
- **HTTPS/TLS** for production deployment

## Technology Stack

| Component          | Technology                          |
|--------------------|-------------------------------------|
| Language           | Java 25                             |
| Framework          | Spring Boot 3.x                     |
| Build Tool         | Maven                               |
| Hashing            | Google Guava (MurmurHash3)          |
| Configuration      | YAML (application.yml)              |
| Containerization   | Docker (multi-stage build)          |
| Validation         | Jakarta Validation                  |
| Logging            | SLF4J                               |
| Testing            | JUnit 5, Mockito, Spring Boot Test  |

## Project Structure

```
ab-experiment-service/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
├── mvnw
├── mvnw.cmd
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/com/durgesh/experiment/ab_experiment_service/
│   │   │   ├── AbExperimentServiceApplication.java
│   │   │   ├── controller/
│   │   │   │   └── ExperimentController.java
│   │   │   ├── service/
│   │   │   │   └── ExperimentService.java
│   │   │   ├── hashing/
│   │   │   │   └── HashingService.java
│   │   │   ├── resolver/
│   │   │   │   ├── BucketResolver.java
│   │   │   │   └── VariantResolver.java
│   │   │   ├── config/
│   │   │   │   ├── ExperimentConfigLoader.java
│   │   │   │   └── ExperimentDefinition.java
│   │   │   ├── model/
│   │   │   │   └── ExperimentConfig.java
│   │   │   └── exception/
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application.properties
│   └── test/
│       └── java/com/durgesh/experiment/ab_experiment_service/
│           ├── AbExperimentServiceApplicationTests.java
│           ├── hashing/
│           │   └── HashingServiceTest.java
│           ├── resolver/
│           │   ├── BucketResolverTest.java
│           │   └── VariantResolverTest.java
│           └── controller/
│               └── ExperimentControllerTest.java
└── target/
    └── ab-experiment-service-0.0.1-SNAPSHOT.jar