# Docker Compose

Le fichier `compose.yaml` à la racine du projet démarre l'infrastructure locale.

## Services

### Kafka (KRaft)

- Image : `confluentinc/cp-kafka:7.6.0`
- Port externe : `9092`
- Port interne (inter-conteneurs) : `29092`
- Données persistées dans le volume `kafka_data`

### Kafka UI

- Image : `provectuslabs/kafka-ui:latest`
- Port : `8090` → accessible sur http://localhost:8090

## Commandes utiles

```bash
make infra-up       # Démarrer
make infra-down     # Arrêter
make infra-reset    # Arrêter + supprimer les volumes
make infra-logs     # Suivre les logs
make kafka-topics   # Lister les topics Kafka
```