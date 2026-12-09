# syntax=docker/dockerfile:1
# =====================================================================
# Etapa 1 (build): compila y empaqueta el fat-jar con Maven + JDK 17
# =====================================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Primero solo el pom.xml para aprovechar la cache de dependencias
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Codigo fuente y configuracion de analisis
COPY config ./config
COPY src ./src

# Las pruebas y el analisis estatico ya corrieron en el job "build-test" del
# pipeline; aqui solo se genera el programa objeto.
RUN mvn -B -q package -DskipTests -Djacoco.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true

# =====================================================================
# Etapa 2 (runtime): solo JRE 17 + el jar (imagen ligera)
# =====================================================================
FROM eclipse-temurin:17-jre-alpine

LABEL org.opencontainers.image.title="ahorcado" \
      org.opencontainers.image.description="Juego del Ahorcado en consola (Java 17) - Equipo 2 ITC" \
      org.opencontainers.image.source="https://github.com/JEAR1904/ahorcado" \
      org.opencontainers.image.licenses="MIT"

# Usuario sin privilegios
RUN addgroup -S juego && adduser -S jugador -G juego

WORKDIR /app
COPY --from=build /build/target/ahorcado.jar /app/ahorcado.jar

# Diccionario externo y archivo de puntuaciones (montable como volumen)
RUN mkdir -p /app/data && chown -R jugador:juego /app
COPY --chown=jugador:juego src/main/resources/palabras.txt /app/data/palabras.txt

ENV AHORCADO_DATA_DIR=/app/data \
    JAVA_OPTS="-Dfile.encoding=UTF-8"

VOLUME ["/app/data"]
USER jugador

# Juego interactivo: ejecutar con  docker run -it --rm <imagen>
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/ahorcado.jar \"$@\"", "--"]
