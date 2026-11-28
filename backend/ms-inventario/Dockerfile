FROM gradle:8.12.1-jdk21 AS builder
WORKDIR /workspace
COPY settings.gradle.kts build.gradle.kts ./
COPY ms-inventario/build.gradle.kts ms-inventario/
COPY ms-usuarios/build.gradle.kts ms-usuarios/
COPY ms-inventario/src ms-inventario/src
RUN gradle :ms-inventario:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/ms-inventario/build/libs/ms-inventario-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]
