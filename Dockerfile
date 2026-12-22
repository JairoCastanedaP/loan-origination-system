# =====================================================================================================
#  Imagen Docker de la API (loan-origination-system)
# =====================================================================================================
#
#  Qué es: la "receta" para construir una IMAGEN, un paquete de solo lectura con el sistema operativo
#  mínimo, Java y el jar de la aplicación. Un CONTENEDOR es esa imagen en ejecución. De una misma imagen
#  se pueden arrancar varios contenedores, cada uno con sus propias variables de entorno.
#
#  Una sola imagen sirve para los perfiles postgres, mysql y memory: el perfil NO se decide aquí, sino al
#  arrancar el contenedor con la variable SPRING_PROFILES_ACTIVE (docker-compose.yml la toma de APP_PROFILE).
#
#  Cómo se usa:
#    docker build -t loan-origination-system .              construir la imagen a mano
#    docker compose --profile app up -d                     construirla (si falta) y arrancarla con la infra
#    docker compose --profile app up -d --build             reconstruirla después de cambiar código
#
#  Ideas clave para leer este archivo:
#    - Cada instrucción (FROM, COPY, RUN...) crea una CAPA. Docker guarda cada capa en caché y solo la
#      vuelve a construir si cambió lo que entra en ella o alguna capa anterior. Por eso el orden importa:
#      primero lo que casi nunca cambia y al final lo que cambia en cada commit.
#    - El archivo tiene DOS ETAPAS (multi-stage). La primera compila; la segunda solo ejecuta. De la
#      primera únicamente se copia el resultado: el JDK, Maven y el código fuente no llegan a la imagen final.
# =====================================================================================================


# =====================================================================================================
#  ETAPA 1 · "build": compilar el jar
# =====================================================================================================

# FROM elige la imagen base, que Docker descarga de Docker Hub la primera vez.
#   eclipse-temurin  = distribución gratuita de OpenJDK, mantenida por Eclipse Adoptium.
#   25-jdk           = Java 25 con el JDK completo (compilador incluido), sobre Ubuntu.
#   AS build         = le da nombre a la etapa para copiar archivos desde ella en la etapa 2.
FROM eclipse-temurin:25-jdk AS build

# Carpeta de trabajo dentro de la imagen; se crea si no existe. Las rutas relativas parten de aquí.
WORKDIR /workspace

# --- Paso 1.1 · Solo lo necesario para descargar dependencias ---------------------------------------
# Se copian el wrapper de Maven y el pom.xml, pero todavía NO el código. Así la capa de dependencias del
# paso 1.2 depende solo de estos archivos y se reutiliza mientras el pom.xml no cambie.
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# --- Paso 1.2 · Descargar todas las dependencias ----------------------------------------------------
# -B = modo batch (sin colores ni preguntas)   -q = solo muestra errores
# --mount=type=cache: caché de BuildKit para ~/.m2 que se conserva entre construcciones, para no volver
#   a descargar las librerías. Vive fuera de la imagen: no la hace más pesada.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q dependency:go-offline

# --- Paso 1.3 · Ahora sí, el código fuente ----------------------------------------------------------
# Si cambias cualquier clase, Docker reconstruye desde aquí y reutiliza los pasos 1.1 y 1.2 de la caché.
COPY src src

# --- Paso 1.4 · Compilar y empaquetar el jar --------------------------------------------------------
# -DskipTests: las pruebas no se corren aquí. Las ejecuta el pipeline de CI antes de construir la imagen,
#   y el contract test de MySQL usa Testcontainers, que necesitaría Docker dentro de Docker.
# -Djacoco.skip=true: sin pruebas no hay cobertura que medir, así que se omite el umbral de JaCoCo.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q package -DskipTests -Djacoco.skip=true

# --- Paso 1.5 · Darle al jar un nombre fijo, sin la versión -----------------------------------------
RUN cp target/loan-origination-system-*.jar application.jar

# --- Paso 1.6 · Separar el jar en capas -------------------------------------------------------------
# Herramienta de Spring Boot (jarmode=tools). Crea extracted/ con 4 carpetas, ordenadas según qué tan
# seguido cambian:
#   dependencies/           librerías de terceros (Spring, Hibernate, Kafka...), unos 100 MB
#   spring-boot-loader/     el arrancador de Spring Boot
#   snapshot-dependencies/  dependencias -SNAPSHOT (hoy ninguna; la carpeta puede quedar vacía)
#   application/            TU código y recursos, unos cientos de KB, junto al application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted


# =====================================================================================================
#  ETAPA 2 · imagen final: solo lo necesario para ejecutar
# =====================================================================================================

# Una imagen distinta y más liviana. Todo lo de la etapa 1 se descarta salvo lo que se copie con
# COPY --from=build.
#   25-jre  = solo el entorno de ejecución de Java: para correr un jar no se necesita compilador.
#   -alpine = variante construida sobre Alpine Linux, una distribución de unos 5 MB. No hay un
#             "FROM alpine" aparte: el sufijo del tag elige la variante del sistema operativo. La imagen
#             eclipse-temurin:25-jre-alpine ya hace internamente FROM alpine y le agrega Java (se puede ver
#             con: docker image inspect eclipse-temurin:25-jre-alpine).
#   Con la variante Ubuntu (25-jre) la imagen pesaba 636 MB; con Alpine pesa unos 490 MB y trae wget para
#   el healthcheck.
FROM eclipse-temurin:25-jre-alpine

# Metadatos de la imagen (estándar OCI). GitHub Container Registry usa "source" para enlazar la imagen
# publicada con el repositorio.
LABEL org.opencontainers.image.title="loan-origination-system" \
      org.opencontainers.image.description="API de originación de créditos con arquitectura hexagonal" \
      org.opencontainers.image.source="https://github.com/JairoCastanedaP/loan-origination-system"

WORKDIR /app

# --- Paso 2.1 · Parches de seguridad del sistema operativo -----------------------------------------
# La imagen base se publica cada cierto tiempo; entre una publicación y otra Alpine corrige paquetes
# (openssl, busybox...). apk upgrade los instala ya. --no-cache no deja el índice de paquetes en la imagen.
# El escaneo de Trivy en el CI detecta si falta alguno.
RUN apk upgrade --no-cache

# --- Paso 2.2 · Usuario sin privilegios -------------------------------------------------------------
# Por defecto los contenedores corren como root. Se crea el grupo y el usuario "app":
#   -S = de sistema    -G app = en el grupo app    -H = sin carpeta personal
# Si alguien comprometiera la API, no tendría permisos de root dentro del contenedor.
RUN addgroup -S app && adduser -S -G app -H app

# --- Paso 2.3 · Copiar las capas de la etapa 1, de la más estable a la que más cambia ---------------
# Cada COPY es una capa de la imagen final. Al cambiar tu código solo cambia la última, así que
# reconstruir, subir al registro (CI) o descargar una nueva versión mueve KB y no 100 MB.
COPY --from=build /workspace/extracted/dependencies/          ./
COPY --from=build /workspace/extracted/spring-boot-loader/    ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/           ./

# --- Paso 2.4 · Desde aquí todo corre como el usuario "app" -----------------------------------------
USER app

# --- Paso 2.5 · Puerto de la API --------------------------------------------------------------------
# EXPOSE solo DOCUMENTA el puerto que escucha la app. No lo abre hacia tu equipo: eso lo hace
# docker-compose.yml con "ports:" (o docker run -p 8085:8085).
EXPOSE 8085

# --- Paso 2.6 · Opciones de la JVM ------------------------------------------------------------------
# MaxRAMPercentage=75: la JVM usa hasta el 75 % de la memoria asignada al CONTENEDOR (no la del equipo).
# ExitOnOutOfMemoryError: si se queda sin memoria, la JVM termina en lugar de seguir viva en mal estado,
#   y Docker o el orquestador pueden reiniciarla.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

# --- Paso 2.7 · Healthcheck: ¿la API está sana? -----------------------------------------------------
# Cada 10 s Docker consulta /actuator/health (Spring Boot Actuator incluye el estado de la base de datos).
# El estado del contenedor pasa de "starting" a "healthy", o a "unhealthy" tras 5 fallos seguidos; se ve
# en docker ps. start-period=40s: margen para que Spring arranque sin contar fallos.
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=5 \
    CMD wget -q -O /dev/null http://localhost:8085/actuator/health || exit 1

# --- Paso 2.8 · Comando de arranque -----------------------------------------------------------------
# Forma de lista (exec form): java es el proceso principal del contenedor (PID 1) y recibe directamente
# la señal de "docker stop", así Spring cierra ordenadamente las conexiones a la base y a Kafka.
# application.jar quedó en /app (capa application/) y encuentra las librerías en /app/lib/ gracias a
# su manifiesto.
ENTRYPOINT ["java", "-jar", "application.jar"]
