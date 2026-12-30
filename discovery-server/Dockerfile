# Build the jar first: mvn package
FROM eclipse-temurin:11-jre
WORKDIR /app
COPY target/discovery-server-0.0.1-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 8761
HEALTHCHECK --interval=5s --timeout=5s --start-period=60s --retries=10 \
  CMD curl -fsS "http://localhost:8761/" >/dev/null || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
