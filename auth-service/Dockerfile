FROM eclipse-temurin:17-jdk
WORKDIR /app
ARG JAR_FILE=target/*.jar
COPY target/*.jar app.jar
# 通过环境变量传入 spring.profiles.active
ENTRYPOINT ["java","-jar","/app/app.jar","--management.endpoints.web.exposure.include=*","--management.endpoint.prometheus.enabled=true"]
