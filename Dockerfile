# Una sola receta para los cuatro servicios: docker build --build-arg SERVICE=flight-service .
FROM eclipse-temurin:17-jdk AS build
ARG SERVICE
WORKDIR /src
COPY . .
RUN sed -i 's/\r$//' mvnw && ./mvnw -q -B -DskipTests -pl common,${SERVICE} package

FROM eclipse-temurin:17-jre
ARG SERVICE
WORKDIR /app
RUN useradd --system app
COPY --from=build /src/${SERVICE}/target/${SERVICE}-1.0.0.jar app.jar
USER app
ENTRYPOINT ["java", "-jar", "app.jar"]
