FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

COPY . .
RUN ./gradlew clean bootJar --no-daemon

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
VOLUME [ "/upload-files" ]
ENTRYPOINT ["java","-jar","/app/app.jar"]
