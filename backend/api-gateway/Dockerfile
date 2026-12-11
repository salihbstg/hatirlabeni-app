# Build aşaması
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY api-gateway/pom.xml .
COPY api-gateway/src ./src

RUN mvn clean package -DskipTests

# Runtime
FROM eclipse-temurin:21-jdk

COPY api-gateway/target/*.jar application.jar

ENTRYPOINT ["java","-jar","application.jar"]