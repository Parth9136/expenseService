# ---- build stage ----
FROM gradle:8.14.3-jdk21 AS build
WORKDIR /workspace
COPY build.gradle settings.gradle gradlew ./
COPY gradle ./gradle
RUN chmod +x ./gradlew || true
COPY src ./src
RUN ./gradlew clean bootJar --no-daemon -x test

# ---- run stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar /app/app.jar
EXPOSE 9820
ENTRYPOINT ["java","-jar","/app/app.jar"]
