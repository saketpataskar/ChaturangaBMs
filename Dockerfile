# ===============================
# Stage 1: Build Frontend (React)
# ===============================
FROM node:18-alpine AS frontend-build
WORKDIR /app/frontend

# Copy package files first to leverage Docker cache
COPY frontend/package*.json ./
RUN npm ci

# Copy the rest of the frontend source code
COPY frontend/ ./

# Build the React app (outputs to /app/frontend/build or /dist)
RUN npm run build

# ===============================
# Stage 2: Build Backend (Java)
# ===============================
FROM maven:3.9.6-eclipse-temurin-17 AS backend-build
WORKDIR /app

# Copy pom.xml and download dependencies (for caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy backend source code
COPY src ./src

# CRITICAL STEP: Copy React build artifacts to Spring Boot's static folder
# This makes Spring Boot serve the React app at the root URL
# Note: Ensure your React build output folder is 'build'. If using Vite, change to 'dist'
COPY --from=frontend-build /app/frontend/build ./src/main/resources/static

# Build the JAR, skipping tests (tests were already run in CI)
RUN mvn clean package -DskipTests

# ===============================
# Stage 3: Runtime (Final Image)
# ===============================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create a non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the JAR from the build stage
COPY --from=backend-build /app/target/*.jar app.jar

# Expose the port Spring Boot runs on
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]