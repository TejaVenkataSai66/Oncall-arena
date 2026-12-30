# Stage 1: Build the Spring Boot WAR
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

RUN mkdir -p /root/.m2 && printf '<settings><mirrors><mirror><id>gcs-central</id><name>GCS Maven Central mirror</name><url>https://maven-central.storage-download.googleapis.com/maven2/</url><mirrorOf>central</mirrorOf></mirror></mirrors></settings>\n' > /root/.m2/settings.xml

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Lightweight runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/*.war app.war

# Render injects PORT automatically (defaults to 8080 locally)
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -XX:TieredStopAtLevel=1 -Dspring.profiles.active=prod -Dserver.port=${PORT:-8080} -Dspring.main.lazy-initialization=true -jar app.war"]