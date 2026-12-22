# Imagen de la API. Una sola imagen sirve para los perfiles postgres, mysql y memory: el perfil se
# elige al arrancar el contenedor con SPRING_PROFILES_ACTIVE, sin reconstruir.
#
#   docker build -t loan-origination-system .
#   docker compose --profile app up -d          (app + PostgreSQL + Kafka)

# ---------- 1. Compilación ----------
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# Primero el wrapper y el pom: las dependencias quedan en caché mientras no cambie el pom.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q dependency:go-offline

# Las pruebas no corren aquí: las ejecuta el pipeline de CI antes de construir la imagen.
COPY src src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q package -DskipTests -Djacoco.skip=true \
    && cp target/loan-origination-system-*.jar application.jar \
    && java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# ---------- 2. Ejecución ----------
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Usuario sin privilegios
RUN addgroup -S app && adduser -S -G app -H app

# Capas de la más estable a la que más cambia: al modificar el código solo se reconstruye la última.
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./

USER app
EXPOSE 8085

# La JVM ajusta la memoria al límite del contenedor
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=5 \
    CMD wget -q -O /dev/null http://localhost:8085/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "application.jar"]
