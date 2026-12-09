# Image d'une application Spring Boot du projet :
#   mvn -DskipTests package
#   docker build --build-arg MODULE=chambre-service -t foyer/chambre-service .
# Le jar est construit avant par Maven : l'image ne contient que Java 17 (JRE) et le jar.
FROM eclipse-temurin:17-jre

ARG MODULE
WORKDIR /app
COPY ${MODULE}/target/${MODULE}-*.jar app.jar

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
