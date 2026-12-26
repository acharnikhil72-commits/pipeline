# syntax=docker/dockerfile:1

# ---- Build stage: runs on the builder's own CPU, the jar is platform independent ----
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests package

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar

# Run as a non-root user
USER 1001

EXPOSE 8761
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
