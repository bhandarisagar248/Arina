# Multi-stage build
# Stage 1: Build the application
FROM maven:3.8.4-openjdk-17 AS build

# Set the working directory
WORKDIR /app

# Copy the pom.xml file
COPY pom.xml .

# Copy the source code
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests

# Stage 2: Runtime image
FROM openjdk:17-jdk-slim

# Set the working directory
WORKDIR /app

# Copy the built JAR from the build stage
COPY --from=build /app/target/ArenaX-0.0.1-SNAPSHOT.jar app.jar
# Expose port 8085
EXPOSE 8085

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"] 