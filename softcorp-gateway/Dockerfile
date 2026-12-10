FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -N install -DskipTests -B
COPY softcorp-gateway/pom.xml ./softcorp-gateway/pom.xml
COPY softcorp-gateway/src ./softcorp-gateway/src
RUN mvn -f softcorp-gateway/pom.xml clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY --from=build /app/softcorp-gateway/target/softcorp-gateway-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
