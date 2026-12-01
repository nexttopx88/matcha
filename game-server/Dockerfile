# Build stage
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

COPY . .

RUN chmod +x ./gradlew \
    && ./gradlew :game-server:bootJar --no-daemon

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/game-server/build/libs/game-server.jar app.jar

EXPOSE 9090

ENTRYPOINT ["java", "-jar", "app.jar"]
