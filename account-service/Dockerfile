FROM gradle:8.11-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle bootWar -x test --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.war app.war
ENTRYPOINT ["java", "-jar", "app.war"]
