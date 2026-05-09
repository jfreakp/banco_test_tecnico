# ── Stage 1: Build ────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY apps/api/pom.xml                 apps/api/pom.xml
COPY apps/api/domain/pom.xml          apps/api/domain/pom.xml
COPY apps/api/application/pom.xml     apps/api/application/pom.xml
COPY apps/api/infrastructure/pom.xml  apps/api/infrastructure/pom.xml
COPY apps/api/web/pom.xml             apps/api/web/pom.xml
COPY apps/api/bootstrap/pom.xml       apps/api/bootstrap/pom.xml

# Cache de dependencias
RUN mvn -f apps/api/pom.xml dependency:go-offline -q

COPY apps/api/ apps/api/
RUN mvn -f apps/api/pom.xml clean package -DskipTests -q

# ── Stage 2: Runtime ───────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S banco && adduser -S banco -G banco
USER banco

COPY --from=build /workspace/apps/api/bootstrap/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
