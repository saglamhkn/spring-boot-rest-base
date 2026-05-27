.PHONY: help run test build docker-build compose-up compose-down k8s-apply k8s-delete clean

help:
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-18s\033[0m %s\n", $$1, $$2}'

run: ## Start the app with docker-compose-managed Postgres + Redis (Spring auto-starts compose)
	./mvnw spring-boot:run

test: ## Run unit and integration tests (Testcontainers needed for IT)
	./mvnw -B verify

build: ## Build the executable jar
	./mvnw -B -DskipTests package

docker-build: ## Build the application Docker image
	docker build -t spring-boot-rest-base:local .

compose-up: ## Start Postgres + Redis only
	docker compose up -d postgres redis

compose-down: ## Stop compose services
	docker compose down -v

k8s-apply: ## Apply Kubernetes manifests via kustomize
	kubectl apply -k k8s/

k8s-delete: ## Delete Kubernetes manifests
	kubectl delete -k k8s/

clean: ## Remove build artifacts
	./mvnw clean
