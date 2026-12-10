# QuickCart Catalogue Delivery Laboratory

This repository accompanies Module 07: Containerization, CI/CD, and Deployment.

The application is intentionally small. The engineering work is concentrated in the delivery files around it:

- `Dockerfile`
- `.dockerignore`
- `compose.yaml`
- `.github/workflows/ci.yml`
- `docs/delivery-decisions.md`

Start with [LABORATORY.md](LABORATORY.md). The strict 60-minute timebox assumes that Maven dependencies and Docker base images have been preloaded as described in the prerequisites.

## Quick commands

```bash
./mvnw verify
docker build -t quickcart/catalog-service:lab .
docker compose up --build -d
```

Windows:

```powershell
mvnw.cmd verify
docker build -t quickcart/catalog-service:lab .
docker compose up --build -d
```

## API

```text
GET /api/products
GET /api/products/{code}
GET /api/about
GET /actuator/health
GET /actuator/health/readiness
GET /actuator/health/liveness
```
