# =====================================================================================================
#  Imagen del segundo proveedor de identidad (Spring Authorization Server)
# =====================================================================================================
#  Misma receta de dos etapas que la imagen de la API. El contexto de construcción es la raíz del
#  repositorio (docker-compose.yml: context ".") para reutilizar el wrapper de Maven sin duplicarlo.
# =====================================================================================================
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY mvnw .
COPY .mvn .mvn
COPY auth-server/pom.xml pom.xml
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q dependency:go-offline
COPY auth-server/src src
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q package -DskipTests
RUN cp target/loan-origination-auth-server-*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre-alpine
LABEL org.opencontainers.image.title="loan-origination-auth-server" \
      org.opencontainers.image.description="Proveedor de identidad OAuth2 de la demo (Spring Authorization Server)" \
      org.opencontainers.image.source="https://github.com/JairoCastanedaP/loan-origination-system"
WORKDIR /app
RUN apk upgrade --no-cache
RUN addgroup -S app && adduser -S -G app -H app
COPY --from=build /workspace/extracted/dependencies/          ./
COPY --from=build /workspace/extracted/spring-boot-loader/    ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/           ./
USER app
EXPOSE 9000
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
HEALTHCHECK --interval=5s --timeout=3s --start-period=30s --retries=10 \
    CMD wget -q -O /dev/null http://localhost:9000/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-jar", "application.jar"]
