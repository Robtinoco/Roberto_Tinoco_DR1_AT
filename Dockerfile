# ============================================================
# Dockerfile — Multi-stage Build da Aplicação
# ============================================================
# Usa duas etapas para otimizar o tamanho da imagem final:
#   1. Build: Maven compila o código e gera o JAR
#   2. Runtime: JRE executa apenas o JAR (sem Maven/fontes)
#
# Resultado: imagem final ~200MB (vs ~800MB com Maven incluso)
# ============================================================

# Estágio 1: Build da aplicação
# Usa imagem Maven com JDK 17 para compilar o projeto
FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .                    # Copia o POM primeiro (cache de dependências)
COPY src ./src                    # Copia o código fonte
RUN mvn clean package -DskipTests  # Compila e empacota (pula testes para agilizar)

# Estágio 2: Execução
# Usa imagem JRE slim (sem ferramentas de compilação)
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar  # Copia apenas o JAR do estágio anterior
EXPOSE 8080                       # Documenta a porta exposta (não publica sozinha)
ENTRYPOINT ["java", "-jar", "app.jar"]       # Comando de execução
