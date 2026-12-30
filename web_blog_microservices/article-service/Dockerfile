FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -q -pl article-service -am -DskipTests package

FROM eclipse-temurin:17-jre
COPY --from=build /app/article-service/target/*.jar /app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app.jar"]
