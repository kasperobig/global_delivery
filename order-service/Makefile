.DEFAULT_GOAL := help

APP_NAME     := order-service
JAR          := target/$(APP_NAME)-*.jar
MVN          := ./mvnw

# ─────────────────────────────────────────────
##@ Build
# ─────────────────────────────────────────────

.PHONY: build
build: ## Compile et package le jar (sans les tests)
	$(MVN) package -DskipTests

.PHONY: build-test
build-test: ## Compile et package en exécutant les tests
	$(MVN) package

.PHONY: clean
clean: ## Supprime le dossier target/
	$(MVN) clean

.PHONY: clean-build
clean-build: clean build ## Clean puis build

# ─────────────────────────────────────────────
##@ Tests
# ─────────────────────────────────────────────

.PHONY: test
test: ## Lance tous les tests
	$(MVN) test

.PHONY: test-report
test-report: test ## Lance les tests et ouvre le rapport HTML
	open target/surefire-reports/*.html 2>/dev/null || \
	  echo "Rapport : target/surefire-reports/"

# ─────────────────────────────────────────────
##@ Run
# ─────────────────────────────────────────────

.PHONY: run
run: ## Démarre l'application (requiert infra up)
	$(MVN) spring-boot:run

.PHONY: run-jar
run-jar: build ## Build puis lance le jar
	java -jar $(JAR)

# ─────────────────────────────────────────────
##@ Infrastructure Docker
# ─────────────────────────────────────────────

.PHONY: infra-up
infra-up: ## Démarre Kafka + Kafka-UI
	docker compose up -d

.PHONY: infra-down
infra-down: ## Arrête et supprime les conteneurs
	docker compose down

.PHONY: infra-logs
infra-logs: ## Affiche les logs de l'infra en temps réel
	docker compose logs -f

.PHONY: infra-reset
infra-reset: ## Arrête l'infra ET supprime les volumes (reset complet)
	docker compose down -v

.PHONY: kafka-topics
kafka-topics: ## Liste les topics Kafka
	docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

# ─────────────────────────────────────────────
##@ Documentation (MkDocs)
# ─────────────────────────────────────────────

.PHONY: docs-install
docs-install: ## Installe MkDocs et ses plugins
	pip3 install mkdocs mkdocs-material mkdocs-mermaid2-plugin

.PHONY: docs-serve
docs-serve: ## Démarre le serveur de docs en local (http://localhost:8000)
	python3 -m mkdocs serve

.PHONY: docs-build
docs-build: ## Génère le site statique dans site/
	python3 -m mkdocs build

.PHONY: docs-clean
docs-clean: ## Supprime le dossier site/ généré
	rm -rf site/

# ─────────────────────────────────────────────
##@ Utilitaires
# ─────────────────────────────────────────────

.PHONY: health
health: ## Vérifie l'état de l'application via Actuator
	curl -s http://localhost:8081/actuator/health | python3 -m json.tool

.PHONY: logs
logs: ## Affiche les logs du jar en cours (nécessite lnav ou tail)
	tail -f /tmp/$(APP_NAME).log 2>/dev/null || echo "Pas de log trouvé dans /tmp/"

.PHONY: help
help: ## Affiche cette aide
	@awk 'BEGIN {FS = ":.*##"; printf "\nUsage:\n  make \033[36m<target>\033[0m\n"} \
	  /^[a-zA-Z_-]+:.*?##/ { printf "  \033[36m%-20s\033[0m %s\n", $$1, $$2 } \
	  /^##@/ { printf "\n\033[1m%s\033[0m\n", substr($$0, 5) } ' $(MAKEFILE_LIST)