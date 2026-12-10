# ARCHITECTURE.md — Arquitectura Limpia y Orquestadores de Casos de Uso (`backend/`)

Este documento establece el diseño técnico interno del módulo `backend/`, garantizando bajo acoplamiento, alta cohesión, facilidad de pruebas TDD y cumplimiento estricto de las reglas de calidad estática.

---

## 1. Principios Arquitectónicos

1. **Desacoplamiento por SPI (`java.util.ServiceLoader`):**
   * El módulo `frontend` conoce únicamente las clases e interfaces ubicadas en `backend/src/main/java/dtos/`.
   * La clase `servicios.JuegoAhorcado` actúa como **Fachada SPI** con constructor público sin parámetros y se expone mediante `backend/src/main/resources/META-INF/services/dtos.ServicioJuego`.
2. **Patrón Orquestador por Caso de Uso:**
   * `servicios.JuegoAhorcado` no contiene reglas de negocio ni manipulación directa de archivos; delega cada operación a un **Orquestador de Caso de Uso** especializado en `servicios.casosuso.*`.
   * Cada orquestador coordina el estado de sesión en memoria, las entidades puras del paquete `dominio.*` y los repositorios de persistencia en `infraestructura.*`.
3. **Pureza del Dominio:**
   * Las clases de `dominio.*` no dependen de `java.io`, variables de entorno ni mensajes de consola.
   * Toda salida hacia el consumidor se expresa mediante enums (`ResultadoIntento`, `EstadoJuego`) y DTOs inmutables o encapsulados (`VistaPartida`, `Puntuacion`).

---

## 2. Estructura Modular de Paquetes (`backend/src/main/`)

```text
backend/src/main/
├── java/
│   ├── dtos/                                   # Contratos públicos compartidos con Frontend
│   │   ├── Dificultad.java                     # Enum: FACIL(10), MEDIA(7), DIFICIL(5)
│   │   ├── EstadoJuego.java                    # Enum: EN_CURSO, GANADA, PERDIDA
│   │   ├── Puntuacion.java                     # DTO de registro de ranking
│   │   ├── ResultadoIntento.java               # Enum: ACIERTO, FALLO, REPETIDA, INVALIDA
│   │   ├── ServicioJuego.java                  # Interfaz SPI principal
│   │   └── VistaPartida.java                   # DTO de estado observable de la partida
│   ├── dominio/                                # Núcleo de reglas de negocio puras
│   │   ├── PalabraOculta.java                  # Enmascaramiento (_), evaluación y normalización
│   │   ├── EstadoPartida.java                  # Ciclo de vida, intentos, letras usadas y transición fin
│   │   ├── ConfiguracionJuego.java             # Dificultad activa, normalización ON/OFF y semilla
│   │   └── CalculadoraPuntaje.java             # Fórmula determinista de puntuación
│   ├── servicios/                              # Capa de Aplicación / Orquestación
│   │   ├── JuegoAhorcado.java                  # Fachada SPI (implementa dtos.ServicioJuego)
│   │   └── casosuso/
│   │       ├── ConfigurarDificultadUC.java     # US-06: Actualiza dificultad en ConfiguracionJuego
│   │       ├── IniciarPartidaUC.java         # US-02 (+ US-07, US-11): Obtiene palabra e inicia EstadoPartida
│   │       ├── ProcesarIntentoLetraUC.java   # US-03 + US-04 (+ US-08): Evalúa intento y estado final
│   │       ├── ConfigurarJuegoUC.java          # US-08 + US-11: Gestiona acentos y semilla
│   │       └── GestionarPuntuacionesUC.java    # US-09: Calcula puntos, persiste y consulta Top 10
│   └── infraestructura/                        # Adaptadores de Persistencia en Archivos
│       ├── DirectorioDatosResolver.java        # Resuelve AHORCADO_DATA_DIR o fallback "data/"
│       ├── RepositorioDiccionarioArchivo.java  # Lectura/parseo de palabras.txt + fallback resources
│       └── RepositorioPuntuacionesCsv.java     # Lectura/escritura UTF-8 de puntuaciones.csv
└── resources/
    ├── META-INF/services/
    │   └── dtos.ServicioJuego                  # Contenido exacto: servicios.JuegoAhorcado
    └── palabras.txt                            # Diccionario embebido de respaldo
```

---

## 3. Trazabilidad entre Historias de Usuario y Componentes

| Paso | Historia | Orquestador (`servicios.casosuso`) | Componentes de Dominio / Infraestructura |
| :---: | :---: | :--- | :--- |
| **1** | `US-06` | `ConfigurarDificultadUC` | `dtos.Dificultad`, `dominio.ConfiguracionJuego` |
| **2** | `US-02` | `IniciarPartidaUC` | `dominio.PalabraOculta`, `dominio.EstadoPartida`, `dtos.VistaPartida` |
| **3** | `US-03` | `ProcesarIntentoLetraUC` | `dominio.PalabraOculta`, `dominio.EstadoPartida`, `dtos.ResultadoIntento` |
| **4** | `US-04` | `ProcesarIntentoLetraUC` | `dominio.EstadoPartida`, `dtos.EstadoJuego`, `dominio.CalculadoraPuntaje` |
| **5** | `US-07` | `IniciarPartidaUC` | `infraestructura.DirectorioDatosResolver`, `infraestructura.RepositorioDiccionarioArchivo` |
| **6** | `US-08` | `ConfigurarJuegoUC`, `ProcesarIntentoLetraUC` | `dominio.ConfiguracionJuego`, `dominio.PalabraOculta` (normalización `java.text.Normalizer`) |
| **7** | `US-11` | `ConfigurarJuegoUC`, `IniciarPartidaUC` | `dominio.ConfiguracionJuego`, `java.util.Random` con semilla `Long` |
| **8** | `US-09` | `GestionarPuntuacionesUC` | `dominio.CalculadoraPuntaje`, `infraestructura.RepositorioPuntuacionesCsv`, `dtos.Puntuacion` |

---

## 4. Reglas de Seguridad y Consistencia de Datos

1. **Ocultamiento de `palabraSecreta`:** `EstadoPartida` construye `VistaPartida` garantizando que `palabraSecreta` sea `""` mientras `estado == EstadoJuego.EN_CURSO`, revelando el valor real únicamente cuando `estado == EstadoJuego.GANADA` o `estado == EstadoJuego.PERDIDA`.
2. **Normalización Segura de Vocales (`US-08`):** Para evitar que `java.text.Normalizer.Form.NFD` convierta la `Ñ` en `N`, se preserva explícitamente `Ñ`/`ñ` antes de eliminar marcas diacríticas (`\p{M}`) sobre las vocales `Á, É, Í, Ó, Ú, Ü`.
3. **Limpieza de Código Heredado:** Las clases sin uso en `backend/src/main/java/infrastructure/` (`SqliteUserRepository.java`, `UserRepository.java`) deben eliminarse en cuanto se limpie la estructura del módulo para evitar dependencias muertas y caída en la métrica de cobertura de JaCoCo.