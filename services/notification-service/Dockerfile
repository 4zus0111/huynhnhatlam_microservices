# Build context = repository root (see infra/docker-compose.yml)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY services ./services
RUN mvn -B -q -pl services/notification-service -am -DskipTests package

FROM eclipse-temurin:21-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system app && useradd --system --gid app app
WORKDIR /app
COPY --from=build /workspace/services/notification-service/target/*.jar app.jar
USER app
ENV JAVA_TOOL_OPTIONS="-Xmx256m"
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
