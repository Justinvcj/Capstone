# Day 23 — Deployment view: Cloud + Docker

**Course topics:** cloud services, AWS vs Azure comparison, containers & Docker basics.
**Excel capstone column:** deployment architecture for the Java app + MySQL, Dockerfile, comparison note.

## Goal
CollabSpace can be packaged and run in containers; a short deployment design for AWS and Azure.

## Before you start (optional)
- Docker Desktop installed if you want to actually run it (design docs alone are the deliverable).

## Agent does (say: `execute Day 23`)
Branch `feature/deployment-view`.
1. `pom.xml`: build a runnable fat jar (`maven-shade-plugin` or `maven-assembly-plugin`, main class `MainModule`) → `target/collabspace.jar`.
2. `Dockerfile` — multi-stage: `maven` + JDK 25 build stage → slim JRE 25 runtime stage; non-root user; DB settings via env vars (PropertyUtil falls back to `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` env vars when present).
3. `docker-compose.yml` — `mysql:8.4` (init scripts mounted from `sql/` via `/docker-entrypoint-initdb.d`, healthcheck) + `app` (depends_on healthy, `stdin_open`/`tty` for the console).
4. `.dockerignore`.
5. `docs/DEPLOYMENT.md` — diagram (Mermaid) of: app container on AWS ECS Fargate / Azure Container Apps; DB on Amazon RDS for MySQL / Azure Database for MySQL Flexible Server; secrets in AWS Secrets Manager / Azure Key Vault; logs in CloudWatch / Azure Monitor. Comparison table (managed DB, container service, secrets, cost model, ease). Note: a console app would become a service + WebSocket gateway in real life — out of scope.

## Verify
```powershell
mvn -q package
java -jar target\collabspace.jar
docker compose up --build        # only if Docker is installed
```

## YOU do manually
1. If Docker is installed: `docker compose run --rm app` and screenshot. Otherwise just the jar.
2. Read DEPLOYMENT.md and be able to draw it on a whiteboard.
3. Cloud MCQ prep. Push. Stand-up.

## Understand it
- Image vs container; why multi-stage builds.
- IaaS / PaaS / SaaS — where RDS and ECS sit.
- Why secrets go in a secrets manager, not the image.
