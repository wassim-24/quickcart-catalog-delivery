# Delivery decisions

Complete these notes during the laboratory.

## Image

- **Why is the build stage separate from the runtime stage?**  
  Separating the build stage (Maven + JDK) from the runtime stage (JRE only) keeps the final image much smaller, removes unnecessary build tools and source code, and reduces the security attack surface.
- **Why does the runtime process use a non-root account?**  
  Running as the non-root `quickcart` user follows the principle of least privilege. If the application is ever compromised, the attacker does not have root permissions inside the container.
- **What data must never be copied into the image?**  
  Secrets and credentials (API keys, passwords, tokens, `.env` files), Git history (`.git`), IDE metadata, local build artifacts (`target/`), and unnecessary documentation.

## Configuration

- **Which values vary by environment?**  
  Environment-specific settings such as `APP_VERSION`, `CATALOG_BANNER`, database URLs, external service endpoints, logging levels, and ports.
- **Which values are safe in ordinary environment or deployment configuration?**  
  Non-sensitive operational settings like `APP_VERSION`, `CATALOG_BANNER`, feature flags, log levels, and public service URLs.
- **Where would confidential values be stored?**  
  In a dedicated secrets manager or platform secret store (e.g., GitHub Actions Secrets, Docker/Kubernetes Secrets, HashiCorp Vault, or a cloud secrets manager), injected at runtime rather than committed to Git or baked into the image.

## Pipeline

- **Which events run verification only?**  
  `pull_request` events targeting `main` run Maven verification (`verify`) and build the Docker image to test the Dockerfile, but do not publish it to the registry.
- **Which events are allowed to publish an image?**  
  `push` events to the `main` branch and version tags matching `v*` (only after the `verify` job succeeds).
- **Which image identifier would be promoted to production: a mutable tag or a digest?**  
  An **immutable image digest** (`sha256:...`), because mutable tags (like `main` or `latest`) can be overwritten, whereas a digest guarantees that the exact verified image content is deployed.

## Delivery evidence and rollback

- **Which commit or branch triggered the verified workflow?**  
  Branch `main`, commit `2c8b9330f7580415456da17f2ad1bd4691bd21e5` (`2c8b933`).
- **What image name, tag, and digest identify the release?**  
  - Image & tags: `ghcr.io/wassim-24/quickcart-catalog:main` and `ghcr.io/wassim-24/quickcart-catalog:sha-2c8b933`
  - Immutable digest: `sha256:d796bb72fc35a6f5e7540cee79cd5976b1d78b96eca0731fb31e8ba1b3a9f454`
- **Which runtime configuration values were supplied by Compose?**  
  - `APP_VERSION=compose-lab`
  - `CATALOG_BANNER="QuickCart Catalogue - Compose"`
- **What proves that the application is ready?**  
  `GET /actuator/health/readiness` returns `{"status":"UP"}` and `docker compose ps` reports the `catalog` container status as `healthy`.
- **Which log entry would help confirm the deployed version?**  
  The Spring Boot startup log line (`Started CatalogApplication in ... seconds`) along with the version/banner response from `GET /api/about`.
- **What would trigger a rollback?**  
  The readiness probe failing or remaining `unhealthy`, startup crash loops in `docker compose logs`, or elevated `5xx` errors on `/api/products`.
- **Which previous known-good image identifier would be restored?**  
  `ghcr.io/wassim-24/quickcart-catalog@sha256:d796bb72fc35a6f5e7540cee79cd5976b1d78b96eca0731fb31e8ba1b3a9f454`
- **How would the restored service be verified?**  
  1. Pin `compose.yaml` to the known-good digest (removing `build:`), then run `docker compose pull catalog` and `docker compose up -d --no-build catalog`.
  2. Confirm `docker compose ps` shows `healthy`.
  3. Confirm `GET /actuator/health/readiness` returns `UP`.
  4. Confirm `GET /api/about` shows the expected version and `GET /api/products` returns HTTP `200`.
  5. Check `docker compose logs catalog` to ensure no startup or runtime errors.
```[cite: 2, 4, 5]

Then save the file and push it:

```powershell
git add docs/delivery-decisions.md
git commit -m "Complete delivery decisions"
git push