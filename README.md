# Basics of Backend Development — Kotlin Coursework

A complete collection of 12 laboratory works covering Kotlin backend development, REST APIs (Ktor & Spring Boot), PostgreSQL persistence, coroutines, automated testing, JWT security, Docker containerization, CI/CD, and production microservice patterns.

## Repository Structure

| Lab | Topic | Directory / Package | Key Technologies |
| :--- | :--- | :--- | :--- |
| **Lab 1** | Development Environment Setup | `app/src/main/kotlin/com/example/lab1` | Kotlin, Gradle, JDK |
| **Lab 2** | Console Calculator & Kotlin Basics | `app/src/main/kotlin/com/example/lab2` | Null safety, `when`, exception handling |
| **Lab 3** | In-Memory Task Manager | `app/src/main/kotlin/com/example/lab3` | Data classes, sealed classes, Repository/Service pattern |
| **Lab 4** | Hello World REST API | `lab4-ktor-hello/` | Ktor Server, Netty, `kotlinx.serialization`, `testApplication` |
| **Lab 5** | CRUD API for Books | `lab5-ktor-books/` | Layered architecture, input validation, HTTP status codes |
| **Lab 6** | Spring Boot REST API | `lab6-spring-tasks/` | Spring Boot, `@RestController`, Bean Validation, `@RestControllerAdvice` |
| **Lab 7** | PostgreSQL Database Integration | `lab7-postgres-tasks/` | PostgreSQL, JetBrains Exposed ORM, HikariCP connection pooling |
| **Lab 8** | Concurrent Data Processing Service | `lab8-concurrent-dashboard/` | Kotlin Coroutines, `async`/`await`, `coroutineScope`, benchmarking |
| **Lab 9** | Unit and Integration Testing | `lab9-testing-tasks/` | JUnit 5, MockK, Ktor `testApplication`, JaCoCo coverage |
| **Lab 10** | JWT Authentication & Authorization | `lab10-jwt-auth/` | `ktor-server-auth-jwt`, HMAC256 tokens, BCrypt hashing, RBAC |
| **Lab 11** | Dockerizing & CI/CD Pipeline | `lab11-docker-deploy/` & `.github/workflows/ci.yml` | Fat JAR, multi-stage `Dockerfile`, Docker Compose, GitHub Actions |
| **Lab 12** | Production Microservice | `lab12-microservice/` | Caffeine Cache, `/health` DB checks, `/metrics/cache`, `CallLogging`, `StatusPages` |

---

## How to Run the Projects

### Prerequisites
- **JDK 17+** (tested with Eclipse Adoptium JDK)
- **PostgreSQL 16+** (for Labs 7 and 12, configured with database `taskmanager`, user `postgres`, password `secret`)

### Running Console Labs (Labs 1–3)
Update `mainClass` in `app/build.gradle.kts` (`com.example.lab1.AppKt`, `com.example.lab2.CalculatorKt`, or `com.example.lab3.MainKt`), then run:
```bash
./gradlew run --console=plain
```

### Running Ktor & Spring Boot Services (Labs 4–12)
Navigate into any lab directory and start the server or test suite:
```bash
# Start a Ktor server (Labs 4, 5, 7, 8, 10, 12)
cd lab12-microservice
./gradlew run

# Start the Spring Boot server (Lab 6)
cd lab6-spring-tasks
./gradlew bootRun

# Run unit & integration tests with JaCoCo coverage report (Lab 9)
cd lab9-testing-tasks
./gradlew test jacocoTestReport

# Run the coroutine concurrency benchmark (Lab 8)
cd lab8-concurrent-dashboard
./gradlew benchmark --console=plain
```

### Running with Docker Compose (Labs 11–12)
```bash
cd lab11-docker-deploy
docker compose up --build
```
