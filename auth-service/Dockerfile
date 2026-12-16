# ===== Etape 1 : compilation avec Maven =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

# ===== Etape 2 : image finale legere, juste pour executer =====
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Securite : on ne lance PAS l'application en root
RUN addgroup -S app && adduser -S app -G app

COPY --from=build /app/target/*.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
