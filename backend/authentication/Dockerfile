
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY authentication/pom.xml ./pom.xml
COPY authentication/src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar application.jar

ENTRYPOINT ["java", "-jar", "application.jar"]
