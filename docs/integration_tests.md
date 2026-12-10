# INTEGRATION.md — Especificación de Pruebas de Integración End-to-End (Frontend ↔ Backend)

**Proyecto:** Juego de Consola «Ahorcado» en Java (`Scrum + XP`)  
**Alcance:** Verificación del ensamblaje SPI (`ServiceLoader`), flujos completos de consola y persistencia real en sistema de archivos (`AHORCADO_DATA_DIR`).

---

## 1. Objetivo de la Suite de Integración

Validar que las dos capas desacopladas del sistema —**Capa de Presentación (`frontend`)** y **Capa de Negocio e Infraestructura (`backend`)**— se descubren dinámicamente mediante `java.util.ServiceLoader` sobre `dtos.ServicioJuego` y ejecutan sin errores todos los flujos funcionales de extremo a extremo (`US-01` a `US-11`), sin depender de implementaciones simuladas (`FakeServicioJuego`).

---

## 2. Arquitectura del Banco de Pruebas de Integración

1. **Desacoplamiento de Módulos (Nivel Reactor Maven):**
   * En el `pom.xml` raíz, `frontend` compila exclusivamente contra `dtos.*` (`backend`).
   * Durante las pruebas de integración de sistema (o en un perfil/paquete de integración tras empaquetar ambos módulos), se verifica que `ServiceLoader.load(ServicioJuego.class)` resuelva la implementación real `servicios.JuegoAhorcado` registrada en `META-INF/services/dtos.ServicioJuego` (evitando caer en el fallback `ServicioNoDisponible`).
2. **Simulación de Consola Interactiva (`System.in` / `System.out`):**
   * Redirección controlada de `InputStream` (secuencia de opciones de menú y letras) y captura de `ByteArrayOutputStream` para validar la salida real renderizada por `App`, `MenuPrincipal`, `PantallaPartida`, `PantallaDificultad`, `PantallaConfiguracion` y `PantallaPuntuaciones` conectadas a `servicios.JuegoAhorcado`.
3. **Aislamiento de Persistencia (`@TempDir` + `AHORCADO_DATA_DIR`):**
   * Cada escenario de integración utiliza directorios temporales aislados con archivos reales `palabras.txt` y `puntuaciones.csv` para garantizar pruebas deterministas y repetibles.

---

## 3. Escenarios de Prueba de Integración (`INT-01` a `INT-07`)

| ID | Flujo Integrado | Historias Cubiertas | Entrada Simulada (Consola + Archivos) | Resultado Esperado de Extremo a Extremo |
| :---: | :--- | :---: | :--- | :--- |
| **`INT-01`** | **Descubrimiento SPI y arranque de aplicación** | `US-01`, `US-02` | Ejecutar `App` sin mocks con `backend` en el classpath y seleccionar `6` (`Salir`). | `ServiceLoader` instancia `servicios.JuegoAhorcado` (no muestra `ServicioNoDisponible`), imprime las 6 opciones del menú y finaliza limpiamente. |
| **`INT-02`** | **Flujo completo de partida ganada + Top 10 CSV** | `US-01`, `US-02`, `US-03`, `US-04`, `US-09` | Configurar semilla `42L`, seleccionar `Nueva partida`, ingresar las letras ganadoras de la palabra esperada, confirmar guardado con alias `"César"` y abrir `3. Puntuaciones`. | El backend calcula los puntos, escribe la fila en `puntuaciones.csv` y `PantallaPuntuaciones` despliega la tabla con el registro recién guardado en el Top 10. |
| **`INT-03`** | **Flujo completo de derrota + Arte ASCII progresivo** | `US-03`, `US-04`, `US-05`, `US-06` | Seleccionar dificultad `Difícil` (`5` intentos), iniciar partida e ingresar `5` letras erróneas consecutivas. | `DibujoAhorcado` renderiza las 5 etapas progresivas del cadalso hasta la figura completa; al llegar a `0` intentos, `MensajesPartida` anuncia derrota y revela `VistaPartida.palabraSecreta`. |
| **`INT-04`** | **Validación de entradas repetidas e inválidas en vivo** | `US-03` | Durante una partida activa, enviar `'7'`, `"AB"`, `""`, una letra errónea `'Z'` y luego repetir `'Z'`. | `PantallaPartida` traduce los enums `INVALIDA` y `REPETIDA` a avisos en consola sin decrementar los intentos restantes. |
| **`INT-05`** | **Carga de diccionario externo y respaldo** | `US-06`, `US-07` | Apuntar directorio de datos a carpeta con `palabras.txt` personalizado (`FACIL;SOL`, `DIFICIL;ALGORITMO`) y probar también con carpeta vacía. | En `FACIL` selecciona únicamente palabras de esa categoría; si falta el archivo externo, recurre sin fallos al `palabras.txt` embebido en `resources`. |
| **`INT-06`** | **Configuración de acentos y semilla desde menú** | `US-08`, `US-11` | Entrar a `5. Configuración`, activar normalización de acentos (`ON`) y fijar semilla `42L`; jugar una palabra con tilde (ej. `"ÁRBOL"`) ingresando vocal plana `'a'`. | `PantallaConfiguracion` actualiza el estado en `JuegoAhorcado`; el backend valida `'a'` como `ACIERTO` y el frontend muestra `Á` revelada en la máscara. |
| **`INT-07`** | **Simulación de entorno Docker (`AHORCADO_DATA_DIR`)** | `US-07`, `US-09` | Ejecutar el JAR ensamblado (o contenedor Docker) con `AHORCADO_DATA_DIR=/app/data` montado en volumen. | Lee `palabras.txt` desde `/app/data` y persiste `puntuaciones.csv` en el volumen externo conservando los récords entre reinicios. |

---

## 4. Criterios de Aceptación de Integración

1. **Cero acoplamiento directo:** Ninguna clase de `frontend/src/main` importa paquetes `dominio.*`, `servicios.*` o `infraestructura.*`; toda comunicación ocurre exclusivamente mediante `dtos.*`.
2. **Coexistencia con suites unitarias:** La ejecución de `mvn -B verify` mantiene al 100 % en verde las suites unitarias de `backend` (`CP-04` a `CP-27`) y `frontend` (`CP-01` a `CP-03`, `CP-14`, `CP-15`, `CP-24`, `CP-25`), sumando las pruebas de integración `INT-01` a `INT-07` con cobertura JaCoCo $\ge 70\%$.