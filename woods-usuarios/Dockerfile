FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/woods-usuarios-*.jar /app/woods-usuarios.jar

RUN mkdir -p /app/data && chown 10001:10001 /app/data
USER 10001:10001
ENV WOODS_PORT=8087 \
    WOODS_BIND=0.0.0.0 \
    WOODS_DB_URL=jdbc:h2:file:/app/data/woods-usuarios
EXPOSE 8087
ENTRYPOINT ["java", "-jar", "/app/woods-usuarios.jar"]
