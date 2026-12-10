FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -N install -DskipTests -B
COPY ms-soporte/pom.xml ./ms-soporte/pom.xml
COPY ms-soporte/src ./ms-soporte/src
RUN mvn -f ms-soporte/pom.xml clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY --from=build /app/ms-soporte/target/ms-soporte-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
