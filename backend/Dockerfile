# Stage 1: build the jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Download libraries from Google's copy of Maven Central. The main server sometimes answers
# "429 Too Many Requests" to shared build machines like Render.
RUN mkdir -p /root/.m2 && printf '%s' '<settings><mirrors><mirror><id>google-central</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' > /root/.m2/settings.xml

COPY pom.xml .
COPY src ./src
# Try up to 3 times, in case a download fails
RUN mvn -B clean package -DskipTests || (sleep 30 && mvn -B clean package -DskipTests) || (sleep 60 && mvn -B clean package -DskipTests)

# Stage 2: small runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/appointment-booking-1.0.0.jar app.jar
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
# So saved times show in Indian time
ENV TZ=Asia/Kolkata
ENTRYPOINT ["java", "-jar", "app.jar"]
