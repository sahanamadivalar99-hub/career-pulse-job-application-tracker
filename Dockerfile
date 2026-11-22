# Build stage using eclipse-temurin:21
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

# Install Maven to build the application
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Copy pom.xml and project source code
COPY pom.xml .
COPY src ./src

# Build target/job-tracker-1.0.0.jar
RUN mvn clean package -DskipTests -B

# Runtime stage using eclipse-temurin:21
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the built jar to target/job-tracker-1.0.0.jar
COPY --from=builder /app/target/job-tracker-1.0.0.jar target/job-tracker-1.0.0.jar

# Create runtime directories for persistent uploads and local fallback DB
RUN mkdir -p /app/data /app/uploads/resumes

# Expose default web port
EXPOSE 8080

# Run target/job-tracker-1.0.0.jar binding dynamically to Render's $PORT
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar target/job-tracker-1.0.0.jar"]
