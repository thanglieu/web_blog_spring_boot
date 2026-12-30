FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -q -pl web-bff -am -DskipTests package

FROM eclipse-temurin:17-jre
COPY --from=build /app/web-bff/target/*.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
