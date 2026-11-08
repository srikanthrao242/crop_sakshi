# Stage 1: Build the JAR (using ARM-compatible JDK)
FROM arm64v8/eclipse-temurin:17-jdk-jammy as builder

# Install SBT (needed for Scala builds)
RUN apt-get update && \
    apt-get install -y curl && \
    curl -sL "https://github.com/sbt/sbt/releases/download/v1.9.8/sbt-1.9.8.tgz" | tar xz -C /usr/local && \
    ln -s /usr/local/sbt/bin/sbt /usr/local/bin/sbt

WORKDIR /app
COPY . /app/

# Build with limited memory (Pi has less RAM)
RUN sbt "project SMSService" assembly

# Stage 2: Minimal runtime image
FROM arm64v8/eclipse-temurin:17-jre-jammy

WORKDIR /app
COPY --from=builder /app/SMSService/target/scala-2.13/SMSService.jar /app/

EXPOSE 9000

# Default environment variables (override when running)
ENV CONSUL_HOST="localhost"
ENV CONSUL_PORT=8500
ENV DB_URL="jdbc:postgresql://localhost:5432"
ENV DB_USER="postgres"
ENV DB_PASSWORD="postgres"

CMD ["java", "-jar", "SMSService.jar"]