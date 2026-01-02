# Bookstore API - CI/CD Demo

This is a simple Spring Boot REST API used to demonstrate a complete Git -> Jenkins -> deploy pipeline.

Quick start

Build locally:

```bash
mvn -B clean package
mvn -B test
```

Run locally:

```bash
java -jar target/bookstore-1.0.0-SNAPSHOT.jar
```

Files of interest

- `Jenkinsfile` - pipeline as code
- `pom.xml` - build configuration
- `src/main/java` - application source
- `src/test/java` - unit tests

Pipeline flow

1. Checkout
2. Build & Test
3. Package
4. Deploy to staging
5. Integration test on staging
6. Promote to production (automated)

See pipeline in Jenkins for exact commands and credentials IDs.
