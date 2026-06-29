FROM eclipse-temurin:17-jre

WORKDIR /app
COPY target/smart-ticket-kb-backend-1.0.0.jar app.jar

ENV TZ=Asia/Shanghai
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
