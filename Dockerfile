FROM eclipse-temurin:17-jdk-alpine as build
VOLUME /tmp
WORKDIR /opt/java-projects/erp-api
COPY . .
RUN chmod +x mvnw
RUN ./mvnw clean install
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:17-jre-alpine as deploy
VOLUME /tmp
WORKDIR /opt/java-projects/erp-api
COPY --from=build /opt/java-projects/erp-api/target/erp-api-0.0.1-SNAPSHOT.jar app.jar
