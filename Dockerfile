# build the jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# run the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/erauto-1.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
