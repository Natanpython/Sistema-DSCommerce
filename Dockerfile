# Compila o projeto com Maven e Java 21.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp clean package -DskipTests

# Executa apenas o JAR, sem Maven ou fontes na imagem final.
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app app
COPY --from=build --chown=app:app /app/target/*.jar /app/app.jar

ENV APP_PROFILE=prod
USER app
EXPOSE 8080

# Railway fornece PORT; localmente, usa 8080.
ENTRYPOINT ["sh", "-c", "exec java -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
