# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY core/pom.xml core/pom.xml
COPY api/pom.xml api/pom.xml
RUN mvn -B -ntp -pl api -am dependency:go-offline || true

COPY core/src core/src
COPY api/src api/src
RUN mvn -B -ntp -pl api -am package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/api/target/asetpinjam-api-0.1.0.jar app.jar
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
