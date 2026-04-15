# Tests

## Lancer les tests

```bash
make test
```

## Lancer avec rapport HTML

```bash
make test-report
```

## Stack de test

- **JUnit 5** via `spring-boot-starter-test`
- **spring-kafka-test** pour les tests d'intégration Kafka (EmbeddedKafka)

## Conventions

- Tests unitaires : `src/test/java/**/*Test.java`
- Tests d'intégration : `src/test/java/**/*IT.java`
