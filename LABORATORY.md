# Module 07 Laboratory - Delivering the QuickCart Catalogue Service

## Purpose

In this laboratory you will take an existing Spring Boot application from source code to a reproducible container deployment.

The application already exposes:

- `GET /api/products`
- `GET /api/products/{code}`
- `GET /api/about`
- Spring Boot Actuator health endpoints

Your task is not to add business functionality. Your task is to create and explain the delivery path around the application.

## Timebox

This laboratory is designed for **60 minutes**.

| Activity | Maximum time |
| --- | ---: |
| Inspect and verify the application | 5 minutes |
| Complete the container image | 15 minutes |
| Run and inspect the container | 10 minutes |
| Deploy locally with Docker Compose | 10 minutes |
| Complete the GitHub Actions pipeline | 15 minutes |
| Review delivery evidence and rollback readiness | 5 minutes |
| **Total** | **60 minutes** |

Stop an activity when its timebox expires and move to the next checkpoint. The objective is a complete delivery path, not extensive customization.

## Learning outcomes

By the end of the laboratory, you should be able to:

1. Distinguish a JAR, a container image, and a running container.
2. Explain the purpose of a multi-stage Docker build.
3. Keep build tools out of the runtime image.
4. Run the application as a non-root user.
5. Supply environment-specific configuration without rebuilding the image.
6. Use Actuator readiness information in a container health check.
7. Define a repeatable local deployment with Docker Compose.
8. Explain the verification and publication stages of a CI pipeline.
9. Connect image identity, runtime health evidence, and rollback readiness.
10. Explain why the same immutable image should be promoted between environments.

## Prerequisites

Required:

- Java 17 or newer
- Docker with Docker Compose
- Git

For the GitHub Actions task:

- A GitHub account
- A repository containing the laboratory project


Verify the main tools:

```bash
java -version
docker version
docker compose version
git --version
```

> **Timebox assumption:** the one-hour plan assumes that Maven dependencies and the two Docker base images are already available or can be downloaded quickly. Before class, run the following commands when possible:
>
> ```bash
> ./mvnw --batch-mode --no-transfer-progress dependency:go-offline
> docker pull maven:3.9.16-eclipse-temurin-17
> docker pull eclipse-temurin:17-jre-noble
> ```

## Repository structure

```text
quickcart-catalog-delivery/
├── .github/workflows/ci.yml
├── .dockerignore
├── Dockerfile
├── compose.yaml
├── docs/delivery-decisions.md
├── requests.http
├── pom.xml
└── src/
```

The files contain numbered `TODO` comments. Complete the tasks in numerical order.

---

# Task 1 - Verify the application

**Maximum time: 5 minutes**

Run the existing tests and package the application.

macOS or Linux:

```bash
./mvnw verify
```

Windows:

```powershell
mvnw.cmd verify
```

Run the JAR:

```bash
java -jar target/quickcart-catalog-delivery-0.0.1-SNAPSHOT.jar
```

In another terminal, verify:

```bash
curl http://localhost:8080/api/products
curl http://localhost:8080/api/about
curl http://localhost:8080/actuator/health
```

Stop the application before continuing.

## Checkpoint 1

- The Maven build succeeds.
- The JAR starts on port `8080`.
- `/api/products` returns three products.
- `/actuator/health` reports `UP`.

---

# Task 2 - Complete the container image

**Maximum time: 15 minutes**

Open `.dockerignore` and `Dockerfile`.

## 2.1 Review the build context

Confirm that `.dockerignore` excludes at least:

- `.git`
- IDE metadata
- `target`
- local environment files
- documentation that is not required by the build

Be prepared to explain why an ignored file cannot be copied by a Dockerfile instruction.

## 2.2 Explain the two stages

The Dockerfile contains:

- a **build stage** with Maven and a JDK
- a **runtime stage** with a JRE

Complete or review the numbered TODOs so that:

1. Dependencies are resolved before application sources are copied.
2. The Maven package phase runs in the build stage.
3. Only the generated JAR is copied to the runtime stage.
4. The runtime process uses the `quickcart` non-root account.
5. Port `8080` is documented.
6. Java launches the JAR as the container process.

Build the image:

```bash
docker build -t quickcart/catalog-service:lab .
```

Inspect the resulting image:

```bash
docker image ls quickcart/catalog-service:lab
docker image inspect quickcart/catalog-service:lab
```

## Checkpoint 2

- The image builds successfully.
- Maven is used only in the build stage.
- The runtime image contains the application JAR.
- The configured runtime user is not `root`.

---

# Task 3 - Run and inspect the container

**Maximum time: 10 minutes**

Start the container with environment-specific values:

```bash
docker run --rm \
  --name quickcart-catalog \
  -p 8080:8080 \
  -e APP_VERSION=container-lab \
  -e CATALOG_BANNER="QuickCart Catalogue - Docker" \
  quickcart/catalog-service:lab
```

Windows PowerShell may use one line:

```powershell
docker run --rm --name quickcart-catalog -p 8080:8080 -e APP_VERSION=container-lab -e "CATALOG_BANNER=QuickCart Catalogue - Docker" quickcart/catalog-service:lab
```

In another terminal:

```bash
curl http://localhost:8080/api/about
curl http://localhost:8080/actuator/health/readiness
```

Confirm the user inside the container:

```bash
docker exec quickcart-catalog id
```

Inspect the logs:

```bash
docker logs quickcart-catalog
```

Stop the container:

```bash
docker stop quickcart-catalog
```

## Checkpoint 3

- The host port maps to the application port in the container.
- `/api/about` shows the supplied configuration values.
- The readiness endpoint reports `UP`.
- The running process is not owned by root.
- Application logs are visible through `docker logs`.

---

# Task 4 - Deploy with Docker Compose

**Maximum time: 10 minutes**

Open `compose.yaml` and complete `TODO 5`.

The Compose deployment must:

- build the local Dockerfile
- assign the image name `quickcart/catalog-service:lab`
- publish port `8080`
- provide `APP_VERSION` and `CATALOG_BANNER`
- check the Actuator readiness endpoint
- restart the service unless it is explicitly stopped

Start the deployment:

```bash
docker compose up --build -d
```

Observe its state:

```bash
docker compose ps
docker compose logs -f catalog
```

Verify the application:

```bash
curl http://localhost:8080/api/about
curl http://localhost:8080/api/products/SKU-77
```

Stop and remove the deployment:

```bash
docker compose down
```

## Checkpoint 4

- One command creates the image and starts the service.
- Compose reports the service as healthy.
- Environment-specific values are supplied outside the image.
- The deployment can be removed predictably.

---

# Task 5 - Complete the CI pipeline

**Maximum time: 15 minutes**

Open `.github/workflows/ci.yml`.

The workflow already separates two jobs:

1. `verify` compiles and tests the project.
2. `image` builds and publishes the container only after verification succeeds.

Complete or review TODOs 6 to 8.

The pipeline must:

- run for pull requests and pushes to `main`
- run for version tags beginning with `v`
- use Java 17
- cache Maven dependencies
- run `mvn verify`
- publish images only outside pull-request builds
- authenticate to `ghcr.io` with the generated `GITHUB_TOKEN`
- generate image tags from branches, commit SHAs, and semantic-version tags
- build the repository Dockerfile
- use the GitHub Actions cache for image layers

Push the project to a GitHub repository and inspect the workflow run.

Before pushing, commit the files:

```bash
git add .
git commit -m "Add container delivery pipeline"
git push
```

After the workflow succeeds, identify:

- the verification job
- the image publication job
- the generated image tags
- the published image digest

> Repository package visibility may need to be changed before another machine can pull the image anonymously.

## Checkpoint 5

- A pull request verifies code but does not publish an image.
- A push to `main` verifies the project before publishing.
- The registry receives an image tagged from repository metadata.
- The image digest identifies immutable content.

---

# Task 6 - Review delivery evidence and rollback readiness

**Maximum time: 5 minutes**

Open `docs/delivery-decisions.md` and complete the final section.

Record the following evidence from your work:

1. the source commit or branch that triggered the workflow
2. the successful verification job
3. the published image name and tag, when publication was completed
4. the immutable image digest, when publication was completed
5. the runtime configuration supplied by Compose
6. the readiness result and one useful log line
7. a condition that would trigger rollback
8. the previous known-good image identifier that would be restored

Write a short rollback plan. It should explain how the running Compose deployment would be changed back to a known-good image and how the restored service would be verified.

When registry publication was not completed, use a clearly labelled example digest and explain where the real value would be obtained.

## Checkpoint 6

You can trace the path from source commit to verified image and explain which evidence would support a deployment decision or rollback.

---

# Acceptance criteria

The laboratory is complete when all mandatory items are satisfied.

## Application verification

- [ ] `./mvnw verify` or `mvnw.cmd verify` succeeds.
- [ ] The packaged JAR can be executed directly.

## Container image

- [ ] `.dockerignore` excludes unnecessary and sensitive local files.
- [ ] The Dockerfile uses separate build and runtime stages.
- [ ] The runtime stage does not contain Maven.
- [ ] The application runs as a non-root user.
- [ ] The image starts successfully.

## Runtime configuration

- [ ] The same image accepts different banner and version values.
- [ ] Actuator readiness is available.
- [ ] Logs are written to the container output stream.

## Compose deployment

- [ ] `docker compose up --build -d` succeeds.
- [ ] Compose reports the service as healthy.
- [ ] The API is available through port `8080`.
- [ ] `docker compose down` removes the deployment.

## CI pipeline

- [ ] Maven verification runs before image publication.
- [ ] Pull requests do not publish images.
- [ ] Registry authentication uses `GITHUB_TOKEN` rather than a password in the workflow.
- [ ] Image tags and labels are generated from Git metadata.
- [ ] The build uses the repository Dockerfile.

## Delivery review

- [ ] The source, workflow run, image name, and digest can be connected.
- [ ] Readiness and runtime logs are identified as deployment evidence.
- [ ] A concrete rollback trigger is documented.
- [ ] A previous known-good image identifier is recorded or clearly exemplified.
- [ ] The rollback verification steps are explained.

---

# Submission

Submit:

1. The repository URL.
2. The completed `Dockerfile`.
3. The completed `compose.yaml`.
4. The completed `.github/workflows/ci.yml`.
5. `docs/delivery-decisions.md` with concise answers.
6. Evidence of a successful Compose deployment.
7. Evidence of a successful GitHub Actions verification job.
8. The published image name and digest, when publication was completed.

Do not submit registry credentials, tokens, `.env` files, or other secrets.

# Reflection questions

1. Why should the runtime image not contain Maven and the full source tree?
2. Which Dockerfile instruction is most likely to invalidate the dependency cache?
3. Why is `latest` insufficient as the only deployment identifier?
4. What is the difference between an image tag and an image digest?
5. Why should a pull request normally verify an image without publishing it?
6. What is the difference between deployment and release?
7. Why can a container process be running while the application is not ready?
8. Which evidence should be checked before and after replacing a Compose service?
9. Why should environment-specific configuration remain outside the image?
10. Which artifact should move from test to production: source code, a rebuilt image, or the already verified image digest?

# Outside the scope

The mandatory hour does not include:

- database containers
- multi-platform image builds
- cloud-provider configuration
- TLS certificates
- production secret stores
- canary automation
- vulnerability-scanner installation
- software-bill-of-material generation

These topics are discussed in the module or can be added as extensions after the core delivery path works.
