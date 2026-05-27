# spring-boot-rest-base

A professional, ready-to-run Spring Boot REST API base. Includes Postgres + Redis, Flyway migrations, validation, global error handling, Actuator probes, Testcontainers-backed integration tests, a multi-stage layered Docker image, Kubernetes manifests, a devcontainer, and GitHub Actions CI/CD.

Designed as a learning + bootstrapping base — clone it, rename the package, and start building.

## Stack

- **Java 21** (LTS, virtual-thread friendly)
- **Spring Boot 4.0** — Web MVC, Data JPA, Data Redis, Validation, Actuator, Flyway
- **PostgreSQL 16** + **Redis 7**
- **Flyway** for schema migrations
- **Testcontainers** for integration tests (spins up real Postgres + Redis)
- **Spring Boot Docker Compose support** — local `compose.yaml` auto-starts on `mvn spring-boot:run`
- **Multi-stage Dockerfile** with layered jars and a non-root runtime user
- **Kubernetes** manifests (Deployment, Service, Ingress, HPA, StatefulSet for Postgres, ConfigMap, Secret) wired via `kustomize`
- **Devcontainer** (Java 21 + Docker-in-Docker + kubectl + gh CLI)
- **GitHub Actions** — CI (build + test) and multi-arch Docker publish to GHCR

## Quick start

### Option A — Devcontainer (recommended)

1. Open the folder in VS Code with the Dev Containers extension.
2. "Reopen in Container" — JDK 21, Maven, Docker, kubectl are all pre-installed.
3. `make run` — Spring Boot auto-starts Postgres + Redis via `compose.yaml`.

### Option B — Local (need Java 21 + Docker)

```bash
./mvnw spring-boot:run
```

Spring Boot's docker-compose integration will start Postgres + Redis automatically and shut them down on app exit.

### Option C — Just bring up the stack

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Verify it works

```bash
curl -s localhost:8080/actuator/health | jq
curl -s -X POST localhost:8080/api/v1/widgets \
  -H 'Content-Type: application/json' \
  -d '{"name":"Sprocket","description":"shiny"}' | jq
curl -s localhost:8080/api/v1/widgets | jq
```

## Project layout

```
src/main/java/com/example/springbase/
├── SpringBootRestBaseApplication.java
├── config/             — Jackson and other config beans
├── domain/             — JPA entities
├── repository/         — Spring Data JPA repositories
├── service/            — business logic, transactions, caching
└── web/                — REST controllers
    ├── dto/            — request/response records
    └── error/          — RFC-style ApiError + @RestControllerAdvice

src/main/resources/
├── application.yml             — base config (profile-aware)
├── application-prod.yml        — prod overrides
└── db/migration/               — Flyway migrations (V1__init_widget.sql)

src/test/java/com/example/springbase/
├── TestcontainersConfiguration.java   — Postgres + Redis containers
├── SpringBootRestBaseApplicationTests.java
└── web/WidgetControllerIT.java        — full MVC integration test

k8s/                  — kustomize-wired manifests
.devcontainer/        — VS Code devcontainer
.github/workflows/    — CI + Docker publish
```

## Endpoints

| Method | Path                       | Description           |
| ------ | -------------------------- | --------------------- |
| GET    | `/api/v1/widgets`          | List (paged + search) |
| GET    | `/api/v1/widgets/{id}`     | Get one               |
| POST   | `/api/v1/widgets`          | Create                |
| PUT    | `/api/v1/widgets/{id}`     | Update                |
| DELETE | `/api/v1/widgets/{id}`     | Delete                |
| GET    | `/actuator/health`         | Liveness + readiness  |
| GET    | `/actuator/prometheus`     | Metrics for Prometheus|

## Testing

```bash
./mvnw verify
```

Integration tests use Testcontainers — Docker must be running. The `@ServiceConnection` annotation wires container endpoints to Spring Boot automatically.

## Building the Docker image

```bash
docker build -t spring-boot-rest-base:local .
docker run --rm -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/appdb \
  -e SPRING_DATA_REDIS_HOST=host.docker.internal \
  -e SPRING_DOCKER_COMPOSE_ENABLED=false \
  spring-boot-rest-base:local
```

The image:
- builds with `eclipse-temurin:21-jdk-alpine`, runs on `21-jre-alpine`
- uses Spring Boot layered jars + `JarLauncher` for fast startup and good Docker cache reuse
- runs as a non-root user with a read-only root filesystem (k8s)

## Deploying to Kubernetes

```bash
kubectl apply -k k8s/
kubectl -n springbase rollout status deploy/springbase
kubectl -n springbase port-forward svc/springbase 8080:80
```

What's in `k8s/`:
- `namespace.yaml` — `springbase` namespace
- `configmap.yaml` + `secret.yaml` — env wiring
- `postgres.yaml` — StatefulSet with a 5Gi PVC
- `redis.yaml` — Deployment + Service
- `deployment.yaml` — app with startup/readiness/liveness probes, non-root, read-only FS, Prometheus scrape annotations
- `service.yaml` + `ingress.yaml` — `springbase.local` via nginx ingress
- `hpa.yaml` — 2-8 replicas on CPU/memory

> Replace `secret.yaml` values and the image in `deployment.yaml` (currently `ghcr.io/saglamhkn/spring-boot-rest-base:latest`) before deploying to anything real.

## CI/CD

- **`.github/workflows/ci.yml`** — runs `./mvnw verify` on every push and PR.
- **`.github/workflows/docker-publish.yml`** — on push to `main` or version tag, builds a multi-arch (amd64+arm64) image and pushes to `ghcr.io/<owner>/spring-boot-rest-base`.

## Configuration

All settings can be overridden by environment variables (see `application.yml`):

| Variable                     | Default                                |
| ---------------------------- | -------------------------------------- |
| `SPRING_PROFILES_ACTIVE`     | `dev`                                  |
| `SPRING_DATASOURCE_URL`      | `jdbc:postgresql://localhost:5432/appdb` |
| `SPRING_DATASOURCE_USERNAME` | `app`                                  |
| `SPRING_DATASOURCE_PASSWORD` | `app`                                  |
| `SPRING_DATA_REDIS_HOST`     | `localhost`                            |
| `SPRING_DATA_REDIS_PORT`     | `6379`                                 |
| `SERVER_PORT`                | `8080`                                 |

## License

MIT
