# Order Service - Interview Exercise

## About
Spring Boot microservice with intentional issues for technical interviews.

## Prerequisites
- Java 11+
- Maven 3.6+

## Quick Start
```bash
mvn clean install
mvn spring-boot:run
```

Application starts at: http://localhost:8080

## Endpoints
- Health: `GET http://localhost:8080/actuator/health`
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:orderdb`, user: `sa`, password: empty)

## Test
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":"user1","productId":"prod1","quantity":2}'
```

Note: Will fail due to missing external services (intentional for demo)

## Interview Task
Review `OrderService.java` and identify critical production issues.
