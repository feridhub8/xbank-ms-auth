# Build stage: compiles the application with the Gradle wrapper.
FROM eclipse-temurin:25.0.5_8-jdk-noble AS build
WORKDIR /workspace

# Gradle files first, so dependencies are cached in their own layer.
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon -q > /dev/null

COPY src src
RUN ./gradlew bootJar --no-daemon -q

# Runtime stage: only the JRE and the application jar.
FROM eclipse-temurin:25.0.5_8-jre-noble
RUN useradd --system --uid 1001 --no-create-home app
WORKDIR /app
COPY --from=build /workspace/build/libs/xbank-ms-auth-*.jar app.jar
USER app
EXPOSE 9001
ENTRYPOINT ["java", "-jar", "app.jar"]
