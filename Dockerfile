FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml mvnw ./
COPY .mvn ./.mvn
RUN mvn -B -q dependency:go-offline
COPY src ./src
COPY dataset ./dataset
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app --home-dir /app app
COPY --from=build --chown=app:app /build/target/Gscore-0.0.1-SNAPSHOT.jar app.jar
COPY --from=build --chown=app:app /build/dataset ./dataset
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]