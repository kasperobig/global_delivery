# Order Service

Microservice de gestion des commandes de la plateforme **Global Delivery**.

## Rôle

Ce service est responsable de :

- La création et le suivi des commandes
- La publication d'événements Kafka (`order.created`, `order.cancelled`, `order.assigned`)
- L'exposition d'une API REST consommée par les autres microservices

## Stack technique

| Composant      | Technologie                  |
|---------------|------------------------------|
| Runtime        | Java 21 + Spring Boot 3.5   |
| Base de données | PostgreSQL (port 5435)      |
| Messaging      | Apache Kafka (KRaft mode)   |
| Stockage fichiers | MinIO (preuves de livraison) |
| Observabilité  | Spring Actuator              |

## Démarrage rapide

```bash
# 1. Démarrer l'infrastructure (Kafka, PostgreSQL…)
make infra-up

# 2. Lancer l'application
make run

# 3. Vérifier que l'appli est en vie
make health
```

L'application écoute sur **http://localhost:8081**.