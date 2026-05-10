# ============================================
# DAYO ERP - Backend Dockerfile
# Multi-stage build para imagen final ligera
# ============================================

# --- Stage 1: Build ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cachear dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Compilar aplicacion
COPY src ./src
RUN mvn clean package -DskipTests -B

# --- Stage 2: Runtime ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuario no-root por seguridad
RUN addgroup -S dayo && adduser -S dayo -G dayo

# Copiar JAR compilado
COPY --from=build /app/target/dayo-erp.jar app.jar
RUN chown -R dayo:dayo /app

USER dayo

EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
