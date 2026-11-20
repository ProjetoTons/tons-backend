# 1. Usa uma imagem leve do Java 21 (JRE)
FROM eclipse-temurin:21-jre-alpine

# 2. Define a pasta de trabalho dentro do container
WORKDIR /app

# 3. Copia o arquivo .jar da sua máquina para o container
COPY target/tons-backend-0.0.1-SNAPSHOT.jar tons-backend-0.0.1-SNAPSHOT.jar

# 4. Declara a porta que o Spring Boot / Java escuta internamente
EXPOSE 8080

# 5. Comando executado quando o container subir
ENTRYPOINT ["java", "-jar", "tons-backend-0.0.1-SNAPSHOT.jar"]