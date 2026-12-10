# ARCHITECTURE.md — Arquitectura Limpia y Orquestadores de Casos de Uso (`backend/`)

Este documento establece el diseño técnico interno del módulo `backend/`, garantizando bajo acoplamiento, alta cohesión, facilidad de pruebas TDD y cumplimiento estricto de las reglas de calidad estática.

---

## 1. Principios Arquitectónicos

1. **Desacoplamiento por SPI (`java.util.ServiceLoader`):**
   * El módulo `frontend` conoce únicamente las clases e interfaces ubicadas en `backend/src/main/java/dtos/`.
   * La clase `servicios.JuegoAhorcado` actúa como **Fachada SPI** y raíz de composición con constructor público sin parámetros, expuesta mediante `backend/src/main/resources/META-INF/services/dtos.ServicioJuego`.
2. **Patrón Orquestador por Caso de Uso:**
   * `servicios.JuegoAhorcado` no contiene reglas de negocio ni manipulación directa de archivos; delega cada operación a uno de los cinco **Orquestadores de Caso de Uso** especializados en `servicios.casosuso.*`.
   * Cada orquestador coordina el estado inmutable en memoria, las entidades puras del paquete `dominio.*` y los puertos de aplicación en `servicios.puertos.*`.
3. **Pureza e Inmutabilidad del Dominio:**
   * Las clases de `dominio.*` no dependen de `java.io`, variables de entorno ni mensajes de consola.
   * Los objetos de dominio y contratos DTO se modelan con `record` de Java 17 y clases inmutables con copias defensivas (`List.copyOf`).
   * Toda salida hacia el consumidor se expresa mediante enums (`ResultadoIntento`, `EstadoJuego`) y DTOs inmutables (`VistaPartida`, `Puntuacion`).
4. **Inversión de Dependencias (DIP) mediante Puertos (`servicios.puertos.*`):**
   * Los casos de uso (`servicios.casosuso.*`) dependen exclusivamente de los puertos `servicios.puertos.Repositorio<T, I>` (operaciones CRUD sobre persistencia) y `servicios.puertos.GeneradorAleatorio` (selección aleatoria con semilla reproducible).
   * Los adaptadores concretos sobre archivos UTF-8 y `java.util.Random` residen exclusivamente en `infraestructura.*` y son inyectados desde `servicios.JuegoAhorcado`.

---

## 2. Estructura Modular de Paquetes (`backend/src/main/`)

```text
backend/src/main/
├── java/
│   ├── dtos/                                   # Contratos públicos compartidos con Frontend
│   │   ├── Dificultad.java                     # Enum: FACIL(10, 1.0), MEDIA(7, 1.5), DIFICIL(5, 2.0)
│   │   ├── EstadoJuego.java                    # Enum: EN_CURSO, GANADA, PERDIDA
│   │   ├── Puntuacion.java                     # Record DTO de registro de ranking CSV
│   │   ├── ResultadoIntento.java               # Enum: ACIERTO, FALLO, REPETIDA, INVALIDA, PARTIDA_TERMINADA
│   │   ├── ServicioJuego.java                  # Interfaz SPI principal
│   │   └── VistaPartida.java                   # Record DTO de estado observable de la partida
│   ├── dominio/                                # Núcleo de reglas de negocio puras (sin java.io)
│   │   ├── CalculadoraPuntaje.java             # Fórmula determinista de puntuación (US-04, US-09)
│   │   ├── ConfiguracionJuego.java             # Record: dificultad activa, normalización ON/OFF y semilla
│   │   ├── EntradaDiccionario.java             # Record: asociación inmutable (Dificultad, palabra)
│   │   ├── EstadoPartida.java                  # Record: ciclo de vida, intentos, historial y transición fin
│   │   ├── NormalizadorAcentos.java            # Normalización canónica NFD de vocales preservando Ñ (US-08)
│   │   └── PalabraOculta.java                  # Enmascaramiento (_), evaluación y revelado con normalización
│   ├── servicios/                              # Capa de Aplicación / Orquestación y Puertos
│   │   ├── JuegoAhorcado.java                  # Fachada SPI (implementa dtos.ServicioJuego)
│   │   ├── puertos/
│   │   │   ├── GeneradorAleatorio.java         # Puerto DIP para generación aleatoria con semilla (US-11)
│   │   │   └── Repositorio.java                # Interfaz única CRUD genérica con DIP (ADR-04)
│   │   └── casosuso/
│   │       ├── ConfigurarDificultadUC.java     # US-06: Actualiza dificultad en ConfiguracionJuego
│   │       ├── ConfigurarJuegoUC.java          # US-08 + US-11: Gestiona acentos y semilla reproducible
│   │       ├── GestionarPuntuacionesUC.java    # US-09: Calcula puntos, persiste y consulta Top 10
│   │       ├── IniciarPartidaUC.java           # US-02 + US-07 + US-11: Filtra diccionario, elige palabra e inicia EstadoPartida
│   │       └── ProcesarIntentoLetraUC.java     # US-03 + US-04 + US-08: Evalúa intento, acentos y estado final
│   └── infraestructura/                        # Adaptadores de Persistencia en Archivos y Aleatoriedad
│       ├── DirectorioDatosResolver.java        # Resuelve AHORCADO_DATA_DIR o fallback "data/"
│       ├── GeneradorAleatorioSemilla.java      # Adaptador sobre java.util.Random con semilla Long/null
│       ├── RepositorioDiccionarioArchivo.java  # Lectura/parseo UTF-8 de palabras.txt + fallback resources
│       └── RepositorioPuntuacionesCsv.java     # Lectura/escritura UTF-8 de puntuaciones.csv
└── resources/
    ├── META-INF/services/
    │   └── dtos.ServicioJuego                  # Contenido exacto: servicios.JuegoAhorcado
    └── palabras.txt                            # Diccionario embebido de respaldo
```

---

## 3. Trazabilidad entre Historias de Usuario y Componentes

| Paso | Historia | Orquestador (`servicios.casosuso`) | Componentes de Dominio, Puertos e Infraestructura |
| :---: | :---: | :--- | :--- |
| **1** | `US-06` | `ConfigurarDificultadUC` | `dtos.Dificultad`, `dominio.ConfiguracionJuego` |
| **2** | `US-02` | `IniciarPartidaUC` | `dominio.PalabraOculta`, `dominio.EstadoPartida`, `dominio.EntradaDiccionario`, `servicios.puertos.Repositorio`, `dtos.VistaPartida` |
| **3** | `US-03` | `ProcesarIntentoLetraUC` | `dominio.PalabraOculta`, `dominio.EstadoPartida`, `dtos.ResultadoIntento` |
| **4** | `US-04` | `ProcesarIntentoLetraUC` | `dominio.EstadoPartida`, `dtos.EstadoJuego`, `dominio.CalculadoraPuntaje` |
| **5** | `US-07` | `IniciarPartidaUC` | `dominio.EntradaDiccionario`, `servicios.puertos.Repositorio`, `infraestructura.DirectorioDatosResolver`, `infraestructura.RepositorioDiccionarioArchivo` |
| **6** | `US-08` | `ConfigurarJuegoUC`, `ProcesarIntentoLetraUC` | `dominio.ConfiguracionJuego`, `dominio.NormalizadorAcentos`, `dominio.PalabraOculta`, `dominio.EstadoPartida` |
| **7** | `US-11` | `ConfigurarJuegoUC`, `IniciarPartidaUC` | `dominio.ConfiguracionJuego`, `servicios.puertos.GeneradorAleatorio`, `infraestructura.GeneradorAleatorioSemilla` |
| **8** | `US-09` | `GestionarPuntuacionesUC` | `dominio.CalculadoraPuntaje`, `servicios.puertos.Repositorio`, `infraestructura.DirectorioDatosResolver`, `infraestructura.RepositorioPuntuacionesCsv`, `dtos.Puntuacion` |

---

## 4. Reglas de Seguridad y Consistencia de Datos

1. **Ocultamiento de `palabraSecreta`:** Tanto `EstadoPartida.aVistaPartida()` como el constructor compacto de `VistaPartida` garantizan que `palabraSecreta` sea `""` mientras `estado == EstadoJuego.EN_CURSO`, revelando el valor real únicamente cuando `estado == EstadoJuego.GANADA` o `estado == EstadoJuego.PERDIDA`.
2. **Normalización Segura de Vocales (`US-08`):** `NormalizadorAcentos` preserva explícitamente `Ñ`/`ñ` antes de aplicar `java.text.Normalizer.Form.NFD` y eliminar marcas diacríticas (`\p{M}+`) sobre las vocales `Á, É, Í, Ó, Ú, Ü`, evitando degradar `Ñ` a `N` y conservando la grafía original al revelar letras en `PalabraOculta`.
3. **Limpieza de Código Heredado y Dobles de Prueba:** Las clases heredadas de SQLite (`SqliteUserRepository`, `UserRepository`) y paquetes vacíos del esqueleto inicial fueron eliminados; el doble en memoria `RepositorioDiccionarioMemoria` reside exclusivamente en `backend/src/test/java/infraestructura/` para aislar pruebas unitarias sin contaminar el artefacto de producción ni degradar JaCoCo.
