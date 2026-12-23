# Build the jar first: mvn -f backend/pom.xml package
FROM eclipse-temurin:25-jre
RUN useradd --system --no-create-home app
WORKDIR /app
COPY backend/target/backend-*.jar app.jar
USER app
# Inside the container the app must listen on all addresses. "docker run -p" decides what is reachable from outside.
ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
