FROM openjdk:21-jdk-slim

WORKDIR /app

# Create non-root user for security
RUN addgroup --system appgroup && adduser --system appuser --ingroup appgroup

# Copy the JAR file
COPY target/authentication-service-*.jar app.jar

# Change ownership to non-root user
RUN chown appuser:appgroup app.jar

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/auth-service/actuator/health || exit 1

# Run the application
CMD ["java", "-jar", "app.jar"]
