# Pehle jar banao: mvn -f backend/pom.xml package
FROM eclipse-temurin:25-jre
RUN useradd --system --no-create-home app
WORKDIR /app
COPY backend/target/backend-*.jar app.jar
USER app
# Container ke andar sab address par sunna zaroori hai; bahar kya khulega ye "docker run -p" tay karta hai.
ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
