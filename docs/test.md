# TEST.md — Especificación de Pruebas TDD, Calidad y Cobertura

Este documento detalla la estrategia de verificación automatizada para la **Capa de Negocio e Infraestructura (`backend/`)** bajo **JUnit 5**, **JaCoCo**, **Checkstyle** y **SpotBugs**.

---

## 1. Principios de Pruebas (TDD y Aislamiento)

1. **Ciclo Rojo $\rightarrow$ Verde $\rightarrow$ Refactor:**
   * Toda prueba unitaria nace antes que la implementación de producción (`commit test:`).
   * Las pruebas deben validar tanto el comportamiento observable a través de la fachada SPI `servicios.JuegoAhorcado` (`dtos.ServicioJuego`) como las reglas internas de los orquestadores (`servicios.casosuso.*`) y entidades de dominio (`dominio.*`).
2. **Aislamiento de Sistema de Archivos (`@TempDir`):**
   * Ninguna prueba debe depender de rutas absolutas locales ni ensuciar la carpeta `data/` del repositorio.
   * Para `US-07` (`palabras.txt`) y `US-09` (`puntuaciones.csv`), inyecta directorios temporales mediante `@TempDir Path tempDir` de JUnit 5 (ya sea configurando la ruta en el repositorio de infraestructura o simulando `AHORCADO_DATA_DIR`).
3. **Verificación del Contrato SPI (`ServiceLoader`):**
   * Incluir una prueba explícita en `US-02` que cargue `ServiceLoader.load(ServicioJuego.class)` y verifique que descubre exactamente una instancia de `servicios.JuegoAhorcado` sin requerir dependencias externas.

---

## 2. Especificación Detallada de Suites de Prueba por Historia (Backend)

### Suite 1 — `US-06`: Niveles de Dificultad (`#26`)
* **Clase sugerida:** `servicios.JuegoAhorcadoDificultadTest` / `dominio.DificultadTest`
* **`CP-12` (Configuración de intentos por nivel):**
  * Verificar que al instanciar `JuegoAhorcado`, la dificultad por defecto sea `Dificultad.MEDIA` (`7` intentos).
  * Seleccionar `Dificultad.FACIL` $\rightarrow$ iniciar partida $\rightarrow$ verificar `intentosRestantes == 10` y `intentosMaximos == 10`.
  * Seleccionar `Dificultad.MEDIA` $\rightarrow$ iniciar partida $\rightarrow$ verificar `intentosRestantes == 7` y `intentosMaximos == 7`.
  * Seleccionar `Dificultad.DIFICIL` $\rightarrow$ iniciar partida $\rightarrow$ verificar `intentosRestantes == 5` y `intentosMaximos == 5`.
* **`CP-13` (Validación de dificultad nula/inválida):**
  * Invocar cambio de dificultad con `null` (o valor fuera de rango si aplica) y verificar que conserva la dificultad vigente o lanza `IllegalArgumentException` controlada sin corromper el estado.

### Suite 2 — `US-02`: Inicio de Partida y Enmascaramiento (`#17`)
* **Clase sugerida:** `servicios.IniciarPartidaTest`
* **`CP-04` (Enmascaramiento inicial y ocultamiento de palabra secreta):**
  * Iniciar partida con palabra conocida `"JAVA"`.
  * Verificar que la máscara/progreso contenga 4 guiones bajos (`_ _ _ _`), `aciertos == 0`, `letrasUsadas` vacía, `estado == EstadoJuego.EN_CURSO` y `VistaPartida.palabraSecreta` vacía (`""`).
* **`CP-05` (Reinicio limpio entre partidas):**
  * Jugar una partida parcial (fallar y acertar letras) e iniciar una segunda partida.
  * Verificar que se limpian las letras usadas/descartadas, se restablecen los intentos al máximo de la dificultad vigente, `estado == EstadoJuego.EN_CURSO` y se genera la nueva máscara.
* **Prueba SPI:** Verificar descubrimiento mediante `ServiceLoader.load(ServicioJuego.class)`.

### Suite 3 — `US-03`: Validación de Letras y Progreso (`#20`)
* **Clase sugerida:** `servicios.ProcesarIntentoLetraTest`
* **`CP-06` (Acierto con múltiples ocurrencias e insensibilidad a mayúsculas/minúsculas):**
  * Palabra `"CASA"`, ingresar `'a'` (minúscula) $\rightarrow$ retorna `ResultadoIntento.ACIERTO`, revela `_ A _ A`, incrementa aciertos y mantiene intactos los intentos restantes.
* **`CP-07` (Fallo de letra válida):**
  * Palabra `"CASA"`, ingresar `'Z'` $\rightarrow$ retorna `ResultadoIntento.FALLO`, mantiene `_ _ _ _`, decrementa en `1` los intentos restantes y registra `'Z'` en letras usadas/descartadas.
* **`CP-08` (Letra repetida sin penalización):**
  * Ingresar `'A'` dos veces consecutivas (o `'Z'` dos veces) $\rightarrow$ la segunda llamada retorna el enum de letra repetida y **no** decrementa intentos.
* **`CP-09` (Entradas inválidas no alfabéticas):**
  * Probar `'7'`, `'@'`, `"AB"`, `" "` y `""` (o `null`) $\rightarrow$ retorna el enum de entrada inválida y **no** decrementa intentos ni altera el progreso.

### Suite 4 — `US-04`: Detección de Victoria o Derrota (`#23`)
* **Clase sugerida:** `servicios.FinPartidaTest`
* **`CP-10` (Victoria al descubrir última letra):**
  * Palabra `"SOL"`, acertar `'S'`, `'O'`, `'L'` con intentos $\ge 1$ $\rightarrow$ `EstadoJuego == EstadoJuego.GANADA`, `VistaPartida.palabraSecreta` revela `"SOL"` y se habilita el puntaje calculado.
* **`CP-11` (Derrota al agotar intentos):**
  * Palabra `"SOL"`, fallar letras distintas hasta reducir `intentosRestantes` a `0` $\rightarrow$ `EstadoJuego == EstadoJuego.PERDIDA` y `VistaPartida.palabraSecreta` revela `"SOL"`.
  * Verificar también que intentar ingresar letras cuando la partida ya está `GANADA` o `PERDIDA` no altera el resultado final.

### Suite 5 — `US-07`: Carga y Filtrado de Diccionario (`#32`)
* **Clase sugerida:** `infraestructura.RepositorioDiccionarioArchivoTest`
* **`CP-16` (Parseo limpio con comentarios y líneas vacías):**
  * Crear archivo temporal `palabras.txt` con líneas válidas (`FACIL;CASA`, `DIFICIL;ALGORITMO`), líneas en blanco, espacios alrededor de `;` y comentarios `# encabezado`. Verificar que carga únicamente las entradas válidas sin lanzar excepciones.
* **`CP-17` (Filtrado estricto por dificultad):**
  * Iniciar múltiples partidas en `FACIL` vs `DIFICIL` y confirmar que cada palabra seleccionada pertenece exclusivamente al subconjunto etiquetado con esa dificultad.
* **`CP-18` (Respaldo automático a `classpath:palabras.txt`):**
  * Apuntar `AHORCADO_DATA_DIR` a un directorio temporal vacío (sin `palabras.txt`) y verificar que carga sin error el diccionario embebido en `src/main/resources/palabras.txt`.

### Suite 6 — `US-08`: Normalización Configurable de Acentos (`#35`)
* **Clase sugerida:** `servicios.NormalizacionAcentosTest`
* **`CP-19` (Normalización activada):**
  * Activar normalización de acentos, iniciar partida con `"ÁRBOL"`, ingresar `'A'` $\rightarrow$ retorna `ACIERTO` y revela `Á _ _ _ _` (conservando la tilde original en la visualización). Probar también ingresar `'Á'` cuando la palabra tiene `'A'`, y verificar que `'Ñ'` no equivale a `'N'`.
* **`CP-20` (Normalización desactivada):**
  * Desactivar normalización de acentos, iniciar partida con `"ÁRBOL"`, ingresar `'A'` $\rightarrow$ retorna `FALLO` y resta `1` intento.

### Suite 7 — `US-11`: Semilla Configurable para Reproducibilidad (`#44`)
* **Clase sugerida:** `servicios.SemillaReproducibleTest`
* **`CP-26` (Determinismo con semilla fija):**
  * Configurar semilla `42L`, iniciar partida y revelar palabra al finalizar; volver a configurar semilla `42L` e iniciar nueva partida con la misma dificultad y diccionario $\rightarrow$ ambas partidas seleccionan exactamente la misma palabra.
* **`CP-27` (Modo aleatorio con semilla `null`):**
  * Configurar semilla `null` y verificar que el servicio inicia partidas normalmente sin fijar secuencia determinista.

### Suite 8 — `US-09`: Cálculo de Puntaje y Ranking Top 10 en CSV (`#38`)
* **Clase sugerida:** `servicios.GestionarPuntuacionesTest`
* **`CP-21` (Cálculo exacto de fórmula y escritura CSV):**
  * Ganar una partida en `MEDIA` con palabra de `4` letras y `5` intentos restantes $\rightarrow$ verificar $\text{Puntos} = \text{Math.round}((5 \times 100 + 4 \times 20) \times 1.5) = 870$.
  * Guardar puntuación con nombre `"Jugador, Uno"` $\rightarrow$ verificar que `puntuaciones.csv` contiene el encabezado `nombre,palabra,dificultad,intentosRestantes,puntos` y la fila sanitizada (`Jugador  Uno,...,870`).
* **`CP-22` (Ordenamiento descendente y límite Top 10):**
  * Poblar `puntuaciones.csv` con `12` registros de distintos puntajes (incluyendo un empate en puntos con distinto número de intentos restantes) $\rightarrow$ verificar que `obtenerTop10()` retorna exactamente `10` elementos ordenados de mayor a menor puntaje (y mayor `intentosRestantes` en empate).
* **`CP-23` (Consulta Top 10 sin archivo previo):**
  * Consultar Top 10 apuntando a un `@TempDir` vacío donde no existe `puntuaciones.csv` $\rightarrow$ retorna lista vacía (`Collections.emptyList()`) sin lanzar excepciones.

---

## 3. Comandos de Ejecución y Umbrales CI/CD

Desde la raíz del proyecto, el pipeline y la verificación local ejecutan:

```bash
# Compilación, pruebas JUnit 5, Checkstyle, SpotBugs y reporte JaCoCo
mvn -B verify
```

| Herramienta | Criterio de Aprobación Obligatorio |
| :--- | :--- |
| **JDK / Compiler** | Compilación limpia bajo **JDK 17**. |
| **JUnit 5 (Surefire)** | `0` fallos y `0` errores en todos los módulos. |
| **JaCoCo** | Cobertura de instrucciones/líneas **$\ge 70\%$** en `backend`. |
| **Checkstyle** | `0` violaciones (`config/checkstyle/checkstyle.xml`: 4 espacios, `{}` obligatorias, $\le 120$ caracteres/línea, sin `import *`). |
| **SpotBugs** | `0` bugs detectados (`config/spotbugs/spotbugs-exclude.xml`). |