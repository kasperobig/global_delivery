# Kafka & Événements

## Topics

| Topic              | Produit par        | Consommé par                      |
|--------------------|--------------------|-----------------------------------|
| `order.created`    | order-service      | delivery-service, notification-service |
| `order.cancelled`  | order-service      | delivery-service, notification-service |
| `order.assigned`   | order-service      | notification-service              |

## Configuration des listeners

Le broker Kafka tourne en mode **KRaft** (sans Zookeeper) avec deux listeners :

```
INTERNAL://kafka:29092   → utilisé par les conteneurs Docker
EXTERNAL://localhost:9092 → utilisé depuis ton Mac / IntelliJ
```

## Consumer group

Le service consomme sous le group-id `order-service-group`.

## Accès Kafka UI

Interface web disponible sur **http://localhost:8090** pour visualiser les topics et les messages.