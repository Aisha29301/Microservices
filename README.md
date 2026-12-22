# Order and Payment Microservices

A small Spring Boot microservices system. A client places an order through an API gateway, the order service calls the payment service, and the services find each other through a Eureka registry.

## Architecture

```mermaid
flowchart LR
    Client --> Gateway["API gateway :8989"]
    Gateway -->|/order/**| Order["Order service :9192"]
    Gateway -->|/payment/**| Payment["Payment service :9191"]
    Order -->|"REST, load balanced"| Payment
    Order --> OrderDB[("H2 in memory")]
    Payment --> PaymentDB[("H2 in memory")]
    Gateway -.-> Registry["Eureka registry :8761"]
    Order -.-> Registry
    Payment -.-> Registry
```

| Service | Port | What it does |
|---|---|---|
| `service-registry` | 8761 | Eureka server where the other services register |
| `cloud-gateway` | 8989 | Single entry point; routes requests by path |
| `order-service` | 9192 | Takes an order, requests payment, saves the order |
| `payment-service` | 9191 | Simulates a payment and stores the result |

## Tech stack

Java 17, Spring Boot 3.3.2, Spring Cloud 2023.0.3 (Gateway MVC, Netflix Eureka, LoadBalancer), Spring Data JPA, H2, Lombok and Maven.

## Run it

You need Maven and JDK 17 or 21. Much newer JDKs can fail to compile the Lombok classes; check which one Maven uses with `mvn -v`.

From the repository root, start each service in its own terminal, with the registry first:

```bash
mvn -f Microservices/service-registry/pom.xml spring-boot:run
```

```bash
mvn -f Microservices/payment-service/pom.xml spring-boot:run
```

```bash
mvn -f Microservices/order-service/pom.xml spring-boot:run
```

```bash
mvn -f Microservices/cloud-gateway/pom.xml spring-boot:run
```

Open http://localhost:8761 to see which services have registered. The gateway can return errors for up to a minute after startup, until it has picked up the other services.

## Try it

Place an order:

```bash
curl -X POST http://localhost:8989/order/bookOrder \
  -H "Content-Type: application/json" \
  -d '{"order": {"id": 201, "name": "Keyboard", "qty": 2, "price": 1500}, "payment": {}}'
```

```json
{
  "order": { "id": 201, "name": "Keyboard", "qty": 2, "price": 1500.0 },
  "amount": 3000.0,
  "transactionId": "ffc253db-d762-46ed-9327-6110968939a3",
  "message": "payment processing successful and order placed"
}
```

`price` is the unit price, so the amount charged is `price` × `qty`.

The payment result is random, so some orders return `there is a failure in payment api, order added to cart` instead.

Look up the payment for an order:

```bash
curl http://localhost:8989/payment/201
```

An order with no payment returns `404 Not Found`.

## Run the tests

```bash
mvn -f Microservices/order-service/pom.xml test
```

```bash
mvn -f Microservices/payment-service/pom.xml test
```

## Design notes

- **Service discovery:** the order service calls `http://PAYMENT-SERVICE/...` through a load-balanced `RestTemplate`, so no payment host or port is hardcoded.
- **Separate data:** each service has its own database. The payment record keeps only the order's ID.

## Current limitations

- Payments are simulated; no real payment provider is connected.
- Data is in memory and is lost on restart.
- The gateway has fallback endpoints, but the circuit breaker configuration is commented out, so they are not used yet.
- Tests cover the order total and the payment lookup; the other services only have startup tests.
