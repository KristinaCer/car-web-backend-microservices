# Build the jar first: mvn package
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY target/pricing-service-0.0.1-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 8082
HEALTHCHECK --interval=5s --timeout=5s --start-period=60s --retries=10 \
  CMD wget -qO /dev/null http://127.0.0.1:8082/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
