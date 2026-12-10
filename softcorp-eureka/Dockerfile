FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -N install -DskipTests -B
COPY softcorp-eureka/pom.xml ./softcorp-eureka/pom.xml
COPY softcorp-eureka/src ./softcorp-eureka/src
RUN mvn -f softcorp-eureka/pom.xml clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY --from=build /app/softcorp-eureka/target/softcorp-eureka-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
