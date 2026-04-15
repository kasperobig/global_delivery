# Vue d'ensemble de l'architecture

## Diagramme de contexte

```mermaid
graph LR
    Client -->|HTTP REST| OrderService
    OrderService -->|JDBC| PostgreSQL[(PostgreSQL)]
    OrderService -->|Produce| Kafka[[Kafka]]
    Kafka -->|Consume| DeliveryService[Delivery Service]
    Kafka -->|Consume| NotificationService[Notification Service]
    OrderService -->|S3 API| MinIO[(MinIO)]
```

## Ports exposés

| Port  | Usage                        |
|-------|------------------------------|
| 8081  | API REST (application)       |
| 5435  | PostgreSQL                   |
| 9092  | Kafka (accès externe)        |
| 8090  | Kafka UI                     |
| 9010  | MinIO                        |