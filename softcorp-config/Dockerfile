FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -N install -DskipTests -B
COPY softcorp-config/pom.xml ./softcorp-config/pom.xml
COPY softcorp-config/src ./softcorp-config/src
RUN mvn -f softcorp-config/pom.xml clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY --from=build /app/softcorp-config/target/softcorp-config-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
