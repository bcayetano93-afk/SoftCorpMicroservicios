FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -N install -DskipTests -B
COPY ms-acceso/pom.xml ./ms-acceso/pom.xml
COPY ms-acceso/src ./ms-acceso/src
RUN mvn -f ms-acceso/pom.xml clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY --from=build /app/ms-acceso/target/ms-acceso-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
