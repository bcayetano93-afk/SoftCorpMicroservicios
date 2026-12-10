FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -N install -DskipTests -B
COPY ms-incidencias/pom.xml ./ms-incidencias/pom.xml
COPY ms-incidencias/src ./ms-incidencias/src
RUN mvn -f ms-incidencias/pom.xml clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY --from=build /app/ms-incidencias/target/ms-incidencias-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
