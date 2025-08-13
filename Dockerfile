# Use OpenJDK 17 as base image
FROM openjdk:17-jdk-slim

# Install curl for downloading maven wrapper
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Make Maven wrapper executable and fix line endings
RUN chmod +x mvnw && sed -i 's/\r$//' mvnw

# Download Maven wrapper JAR if it doesn't exist
RUN if [ ! -f .mvn/wrapper/maven-wrapper.jar ]; then \
    curl -o .mvn/wrapper/maven-wrapper.jar https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.1.0/maven-wrapper-3.1.0.jar; \
    fi

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Expose port 8081
EXPOSE 8081

# Run the application
CMD ["java", "-jar", "target/chat-app-0.0.1-SNAPSHOT.jar"]
