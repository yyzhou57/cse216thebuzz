# ─── Build Stage ───────────────────────────────────────────────────────────────
FROM maven:3.9.0-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml ./
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# ─── Run Stage ─────────────────────────────────────────────────────────────────
FROM openjdk:17-slim
WORKDIR /app

# Copy the fat‑jar from the builder stage
COPY --from=builder /app/target/backend-1.0-SNAPSHOT-jar-with-dependencies.jar app.jar

# Let Dokku know what port your app listens on (for documentation—actual binding via code)
EXPOSE 7000

# Extract the jar contents and verify the structure
RUN mkdir -p /app/classes && \
    cd /app/classes && \
    jar -xf /app/app.jar && \
    echo "Listing root contents of /app/classes:" && \
    ls -la /app/classes && \
    echo "Listing all edu directory contents:" && \
    find /app/classes/edu -type f -name "*.class" | sort && \
    echo "Looking specifically for App.class:" && \
    find /app/classes -name "App.class"

# Run the application with expanded classpath 
CMD ["java", "-verbose:class", "-cp", "/app/classes:/app/classes/*:/app/app.jar", "edu.lehigh.cse216.skibidihawks.backend.App"]
