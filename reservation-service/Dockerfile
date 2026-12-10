# ============================================================
#  Dockerfile "multi-étapes" : on compile dans une 1re image,
#  puis on ne garde que le résultat dans une 2e image légère.
#  -> Le prof n'a PAS besoin d'installer Java ni Maven.
# ============================================================

# ---------- Étape 1 : compilation avec Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
# On copie d'abord le pom.xml seul : Docker garde les bibliothèques en cache
COPY pom.xml .
RUN mvn -q dependency:go-offline
# Puis le code. "mvn package" compile ET lance les tests unitaires
COPY src ./src
RUN mvn -q package

# ---------- Étape 2 : image finale, juste Java (JRE) + notre app ----------
FROM eclipse-temurin:21-jre-alpine
# Sécurité : l'application ne tourne pas en "root"
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /build/target/app.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
