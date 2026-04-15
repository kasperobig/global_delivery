# Variables d'environnement

Toutes les valeurs sont définies dans `src/main/resources/application.yaml`.

## Application

| Variable                        | Valeur par défaut | Description              |
|---------------------------------|-------------------|--------------------------|
| `server.port`                   | `8081`            | Port HTTP                |
| `spring.application.name`       | `order-service`   | Nom du service           |

## Base de données

| Variable                        | Valeur par défaut                          |
|---------------------------------|--------------------------------------------|
| `spring.datasource.url`         | `jdbc:postgresql://localhost:5435/order_db` |
| `spring.datasource.username`    | `order_user`                               |
| `spring.datasource.password`    | `order_pass`                               |

## Kafka

| Variable                                | Valeur par défaut    |
|-----------------------------------------|----------------------|
| `spring.kafka.bootstrap-servers`        | `localhost:9092`     |
| `spring.kafka.consumer.group-id`        | `order-service-group` |
| `kafka.topics.order-created`            | `order.created`      |
| `kafka.topics.order-cancelled`          | `order.cancelled`    |
| `kafka.topics.order-assigned`           | `order.assigned`     |

## MinIO

| Variable           | Valeur par défaut               |
|--------------------|----------------------------------|
| `minio.endpoint`   | `http://localhost:9010`          |
| `minio.access-key` | `minioadmin`                     |
| `minio.secret-key` | `minioadmin`                     |
| `minio.bucket`     | `delivery-proofs`                |