FROM gradle:8.12.1-jdk21 AS builder
WORKDIR /workspace
COPY settings.gradle.kts build.gradle.kts ./
COPY ms-inventario/build.gradle.kts ms-inventario/
COPY ms-usuarios/build.gradle.kts ms-usuarios/
COPY ms-usuarios/src ms-usuarios/src
RUN gradle :ms-usuarios:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/ms-usuarios/build/libs/ms-usuarios-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]
