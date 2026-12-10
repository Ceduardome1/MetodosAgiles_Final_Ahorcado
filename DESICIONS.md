# DESICIONS.md — Registro de Decisiones Arquitectónicas y de Contratos (ADR)

> **Principio Rector:** Todas las decisiones de diseño, contratos públicos (`dtos.*`), persistencia y manejo de excepciones de este proyecto se toman estrictamente con base en **[`docs/ers.md`](docs/ers.md) como fuente suprema de verdad**. Ante cualquier discrepancia entre borradores previos o código heredado, prevalece lo especificado en [`docs/ers.md`](docs/ers.md).

---

## ADR-01: Alineación Estricta de Contratos `dtos.*` con `docs/ers.md`

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Contexto:** Los contratos iniciales introducidos en el PR `#47` presentaban diferencias respecto a `docs/ers.md` y `docs/test.md` (nombres de constantes en `EstadoJuego`, campos de `Puntuacion`, ausencia de `letrasFalladas`/`aciertos`/`puntaje` en `VistaPartida` y nombre del método `top10()`). Dado que el módulo `frontend` aún no importaba `dtos.*`, se congelan las firmas definitivas antes de implementar los casos de uso.
* **Decisiones:**
  1. **`dtos.EstadoJuego`:** Se renombran `VICTORIA`/`DERROTA` a **`GANADA`** y **`PERDIDA`**, conservando `EN_CURSO`, en correspondencia exacta con `US-04`, `CP-10` y `CP-11` de `docs/ers.md`.
  2. **`dtos.Dificultad`:** Se conservan `FACIL("Fácil", 10)`, `MEDIA("Media", 7)` y `DIFICIL("Difícil", 5)`, añadiendo el multiplicador de puntaje (`1.0`, `1.5`, `2.0`) y `getMultiplicador()` conforme a `docs/ers.md` §3.1 y §3.3.
  3. **`dtos.ResultadoIntento`:** Se mantiene `ACIERTO`, `FALLO`, `REPETIDA`, `INVALIDA` y `PARTIDA_TERMINADA` para cubrir `US-03` y los intentos posteriores al fin de partida (`docs/test.md` `CP-11`).
  4. **`dtos.VistaPartida`:** Se define como `record` inmutable con copias defensivas (`List.copyOf`) e incorpora `int aciertos` (número de posiciones reveladas en la palabra secreta, iniciando en `0`), `List<Character> letrasFalladas` (descartes separados de `letrasUsadas`) e `int puntaje` (`0` mientras esté `EN_CURSO` o `PERDIDA`; puntaje calculado al alcanzar `GANADA`). El constructor compacto garantiza además que `palabraSecreta` sea siempre `""` mientras `estado == EstadoJuego.EN_CURSO`.
  5. **`dtos.Puntuacion`:** Se define como `record` inmutable con el esquema exacto del archivo CSV definido en `docs/ers.md` §3.3 (`nombre,palabra,dificultad,intentosRestantes,puntos`):
     ```java
     public record Puntuacion(
             String nombre,
             String palabra,
             Dificultad dificultad,
             int intentosRestantes,
             int puntos)
     ```
  6. **`dtos.ServicioJuego`:**
     * `Puntuacion guardarPuntuacion(String nombre) throws IOException`: retorna el registro `Puntuacion` persistido y conserva la excepción verificada `IOException`.
     * `List<Puntuacion> obtenerTop10() throws IOException`: renombrado desde `top10()` para corresponder con la documentación (`docs/test.md`).
     * `Optional<Long> getSemilla()`: se mantiene `Optional<Long>` junto con `setSemilla(Long)` (`null` para modo aleatorio).

---

## ADR-02: Preferencia por `record` y Clases Inmutables

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Decisión:** Todos los DTOs, objetos de valor y respuestas entre capas deben modelarse preferentemente con `record` de Java 17 o clases inmutables con atributos `private final` y copias defensivas (`List.copyOf`, `Collections.unmodifiableList`), evitando exposición de referencias mutables (`SpotBugs EI_EXPOSE_REP`).

---

## ADR-03: Política de Manejo de Excepciones por Controlador Específico

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Decisión:**
  1. Las entidades de dominio, DTOs y casos de uso **validan estrictamente sus precondiciones** y lanzan excepciones tipadas explícitas sin corromper el estado interno:
     * `IllegalArgumentException`: parámetros nulos, vacíos o fuera de rango (por ejemplo, `setDificultad(null)` en `CP-13`, nombres en blanco o valores numéricos negativos).
     * `IllegalStateException`: operaciones invocadas fuera del ciclo de vida permitido (por ejemplo, intentar una letra o consultar `vistaActual()` sin partida iniciada, o invocar `guardarPuntuacion(...)` cuando la partida no está en `EstadoJuego.GANADA`).
     * `IOException`: fallos reales de lectura/escritura en archivos de texto plano (`palabras.txt` o `puntuaciones.csv`), manteniendo el comportamiento controlado de `CP-23` (archivo inexistente retorna lista vacía sin lanzar excepción).
  2. **Todas las excepciones son manejadas por el controlador/consumidor específico** en la frontera correspondiente, nunca silenciadas ni tragadas silenciosamente en dominio o infraestructura.

---

## ADR-04: Persistencia con Interfaz de Repositorio Único e Inversión de Dependencias (DIP)

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Contexto:** `docs/ers.md` §2.3 prohíbe el uso de bases de datos (SQLite) y exige persistencia en archivos de texto plano UTF-8 dentro de `AHORCADO_DATA_DIR` (respaldo `data/`). Existían clases muertas heredadas (`infrastructure/SqliteUserRepository.java` y `infrastructure/UserRepository.java`).
* **Decisión:**
  1. Se eliminan `SqliteUserRepository.java` y `UserRepository.java`.
  2. Se define una **interfaz única genérica de servicio de repositorio** con las operaciones CRUD básicas en [`servicios.puertos.Repositorio<T, I>`](backend/src/main/java/servicios/puertos/Repositorio.java):
     * `guardar(T entidad)`
     * `buscarPorId(I id)`
     * `listarTodos()`
     * `actualizar(I id, T entidad)`
     * `eliminarPorId(I id)`
  3. **Inversión de Dependencias (DIP):**
     * La capa `dominio.*` permanece 100 % libre de `java.io`.
     * Los orquestadores de casos de uso (`servicios.casosuso.*`) dependen **exclusivamente** de la abstracción `servicios.puertos.Repositorio<T, I>`.
     * La capa `infraestructura.*` provee las implementaciones concretas de dicha interfaz sobre archivos UTF-8 (`RepositorioDiccionarioArchivo`, `RepositorioPuntuacionesCsv`), inyectadas por constructor para facilitar pruebas unitarias aisladas con `@TempDir`.

---

## ADR-05: Flujo de Integración de Ramas en `main` Local y Publicación vía Fork y PR

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Contexto:** El desarrollo del módulo `backend` se realiza desde un fork (`rem`: `Ceduardome1/MetodosAgiles_Final_Ahorcado`) y se integra al repositorio principal (`JEAR1904/MetodosAgiles_Final_Ahorcado`) mediante Pull Requests desde `Ceduardome1:main` hacia `JEAR1904:main`. Al haberse desarrollado múltiples historias encadenadas (`feature/us-06-dificultad`, `feature/us-02-inicio-partida`, `feature/us-03-letras`) sin fusionarlas previamente en el `main` local, las funcionalidades quedaron aisladas fuera de `main`, generando desfase al intentar publicar cambios hacia el fork y el PR.
* **Decisión:**
  1. **Rama por historia desde `main` local:** Cada historia de usuario (`US-XX`) se implementa en su propia rama `feature/us-XX-nombre` creada a partir de `main` local actualizado, respetando el ciclo TDD (`test:` $\rightarrow$ `feat:`).
  2. **Integración obligatoria al `main` local al concluir cada historia:** Una vez implementada y verificada la rama `feature/us-XX-nombre`, debe fusionarse obligatoriamente en `main` local mediante `git merge --no-ff feature/us-XX-nombre` antes de cerrar la tarea o comenzar la siguiente historia. Esto preserva el historial de cada rama y mantiene `main` como primer padre (`--first-parent`).
  3. **Prohibición de ramas terminadas huérfanas:** Antes de dar por concluido cualquier ciclo local, se verifica con `git branch --no-merged main` que no quede ninguna rama implementada fuera de `main` local y se ejecuta `mvn -B verify` desde `main`.
  4. **Publicación controlada hacia el Fork y Pull Request:** Se mantiene el candado de seguridad local (sin `git push` ni `gh pr create` automáticos). Cuando el desarrollador revise y apruebe su `main` local (o autorice explícitamente al agente), el orden obligatorio de publicación es:
     1. Subir `main` local al fork: `git push rem main`.
     2. Abrir o actualizar el Pull Request desde `Ceduardome1:main` hacia `JEAR1904:main` vinculando los sub-issues cerrados (`Closes #ID`).
