# 1. Etapa de Construção (Build)
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
WORKDIR /app/backend
RUN mvn clean package -DskipTests

# 2. Etapa de Execução (Run)
FROM eclipse-temurin:21-jdk
WORKDIR /app
# Copia o .jar gerado na etapa anterior
COPY --from=build /app/backend/target/sentinela-api-0.0.1-SNAPSHOT.jar app.jar

# Libera a porta 8080
EXPOSE 8080

# Comando para iniciar o robô
ENTRYPOINT ["java", "-jar", "app.jar"]