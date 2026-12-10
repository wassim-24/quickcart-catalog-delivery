# syntax=docker/dockerfile:1

# TODO 2: explain why the build stage contains Maven and a JDK.
FROM maven:3.9.16-eclipse-temurin-17 AS build
WORKDIR /workspace

# Copy the descriptor first so dependency resolution can be cached.
COPY pom.xml .
RUN mvn --batch-mode --no-transfer-progress dependency:go-offline

COPY src ./src
RUN mvn --batch-mode --no-transfer-progress clean package

# TODO 3: explain why the runtime stage must not contain Maven or a full JDK.
FROM eclipse-temurin:17-jre-noble AS runtime

# curl is present only so the Compose health check can call Actuator.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system quickcart \
    && useradd --system --gid quickcart --home-dir /app quickcart

WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar

# TODO 4: keep the process unprivileged.
USER quickcart:quickcart

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
