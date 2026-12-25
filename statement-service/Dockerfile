# ── Build stage ────────────────────────────────────────────────────────────────
FROM gradle:8.11-jdk21 AS build
WORKDIR /app

COPY build.gradle settings.gradle ./
RUN gradle --no-daemon dependencies

COPY src/ src/
RUN gradle --no-daemon bootJar -x test

# ── Runtime stage ──────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN addgroup --system app && adduser --system --ingroup app app

COPY --from=build /app/build/libs/*.jar app.jar

USER app
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
