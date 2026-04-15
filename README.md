# Global Delivery

Monorepo containing the backend microservices for the Global Delivery platform.

## Services

| Service | Description |
|---------|-------------|
| [order-service](./order-service) | Handles order creation and lifecycle management |
| [dispatch-service](./dispatch-service) | Handles order dispatching and delivery coordination |

## Tech Stack

- Java / Spring Boot
- Apache Kafka (messaging)
- PostgreSQL (order-service)
- Redis (dispatch-service)
- Docker Compose

## Getting Started

Each service can be run independently. Navigate to the service directory and run:

```bash
./mvnw spring-boot:run
```

Or with Docker Compose:

```bash
docker compose up
```
