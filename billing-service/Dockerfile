# ---- Build Stage ----
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom.xml and resolve dependencies first (layer caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the rest of the source
COPY src ./src

# Package the app (skip tests for speed)
RUN mvn clean package -DskipTests

# ---- Run Stage ----
FROM openjdk:21-jdk AS runner

WORKDIR /app

# Copy the built jar from the builder stage
COPY --from=builder /app/target/billing-service-0.0.1-SNAPSHOT.jar app.jar

# Expose ports (optional unless needed for external access)
EXPOSE 4001
EXPOSE 9001

# Start the app
ENTRYPOINT ["java", "-jar", "app.jar"]
