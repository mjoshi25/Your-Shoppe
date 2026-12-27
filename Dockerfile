# syntax=docker/dockerfile:1
# ASMJ Shoppe - Java 17 multi-stage build for Render
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
COPY maven-settings.xml ./maven-settings.xml
COPY src ./src

# Reuse downloaded Maven dependencies when the builder retains its cache.
# Do not use -U: it forces unnecessary remote update checks.
RUN --mount=type=cache,target=/root/.m2,sharing=locked     mvn -B -s maven-settings.xml -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser
COPY --from=build /workspace/target/*.jar /app/app.jar
USER appuser
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Dfile.encoding=UTF-8"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
