# Démarrage rapide

## Prérequis

- Java 21
- Docker + Docker Compose
- Maven (ou utiliser le wrapper `./mvnw` inclus)
- Python 3 + pip (pour la documentation MkDocs)

## 1. Démarrer l'infrastructure

```bash
make infra-up
```

Cela lance **Kafka** et **Kafka UI** en arrière-plan.

## 2. Lancer l'application

```bash
make run
```

L'application démarre sur **http://localhost:8081**.

## 3. Vérifier l'état

```bash
make health
```

Réponse attendue :
```json
{
  "status": "UP"
}
```

## 4. Accéder à Kafka UI

Ouvrir **http://localhost:8090** dans le navigateur.

## Arrêter l'environnement

```bash
make infra-down
```
