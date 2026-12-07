# ---- Stage 1: build the jar with Maven + JDK 25 ----
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# copy the Maven wrapper + pom first so dependencies are cached between builds
COPY .mvn .mvn
COPY mvnw pom.xml ./
# strip Windows line endings (CRLF) that break the script on Linux, then make it runnable
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -q dependency:go-offline

COPY src src
# skip tests: they'd try to connect to the database during the build
RUN ./mvnw -q package -DskipTests

# ---- Stage 2: run with only the JRE (smaller image) ----
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# let Java use up to 75% of the container's memory (Render's free tier is small)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]