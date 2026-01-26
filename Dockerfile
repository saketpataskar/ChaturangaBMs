# ===============================
# Stage 1: Build Frontend (React)
# ===============================
FROM node:18-alpine AS frontend-build
WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm ci

COPY frontend/ ./
# This creates the 'dist' folder
RUN npm run build

# ===============================
# Stage 2: Build Backend (Java)
# ===============================
# FIX: Using JDK 21 to support your Java 18 code
FROM maven:3.9.6-eclipse-temurin-21 AS backend-build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

# Copy the frontend 'dist' folder to Spring Boot's static resources
COPY --from=frontend-build /app/frontend/dist ./src/main/resources/static

# Build the JAR
RUN mvn clean package -DskipTests

# ===============================
# Stage 3: Runtime (Final Image)
# ===============================
# FIX: Runtime must also be JDK 21 (or 18+)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=backend-build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]