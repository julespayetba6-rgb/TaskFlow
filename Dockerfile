FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/taskflow-1.2.0-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
