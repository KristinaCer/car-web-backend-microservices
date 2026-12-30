# Build the jar first: mvn package
FROM eclipse-temurin:11-jre
WORKDIR /app
COPY target/vehicles-api-0.0.1-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 8080
HEALTHCHECK --interval=5s --timeout=5s --start-period=60s --retries=10 \
  CMD curl -fsS "http://localhost:8080/swagger-ui.html" >/dev/null || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
