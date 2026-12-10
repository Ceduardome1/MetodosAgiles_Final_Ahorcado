package servicios.casosuso;

import dominio.EntradaDiccionario;
import dtos.Dificultad;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import servicios.puertos.GeneradorAleatorio;
import servicios.puertos.Repositorio;

/**
 * Orquestador del caso de uso US-07: carga de entradas desde el puerto {@link Repositorio},
 * filtrado estricto por {@link Dificultad} activa y seleccion aleatoria reproducible con semillas (US-11).
 */
public final class SeleccionarPalabraUC {

    private final Repositorio<EntradaDiccionario, String> repositorioDiccionario;
    private final Random generadorPorDefecto;

    /**
     * Crea el orquestador con generacion aleatoria estandar.
     *
     * @param repositorioDiccionario puerto de acceso a las entradas del diccionario (no nulo)
     * @throws IllegalArgumentException si {@code repositorioDiccionario} es nulo
     */
    public SeleccionarPalabraUC(Repositorio<EntradaDiccionario, String> repositorioDiccionario) {
        this(repositorioDiccionario, null);
    }

    /**
     * Crea el orquestador con soporte opcional de semilla determinista (US-11).
     *
     * @param repositorioDiccionario puerto de acceso a las entradas del diccionario (no nulo)
     * @param semilla semilla numerica para {@link Random}, o {@code null} para modo aleatorio estandar
     * @throws IllegalArgumentException si {@code repositorioDiccionario} es nulo
     */
    public SeleccionarPalabraUC(Repositorio<EntradaDiccionario, String> repositorioDiccionario, Long semilla) {
        if (repositorioDiccionario == null) {
            throw new IllegalArgumentException("repositorioDiccionario no puede ser nulo");
        }
        this.repositorioDiccionario = repositorioDiccionario;
        this.generadorPorDefecto = (semilla == null) ? new Random() : new Random(semilla);
    }

    /**
     * Obtiene todas las entradas del diccionario que pertenecen estrictamente a la dificultad indicada.
     *
     * @param dificultad dificultad activa para el filtrado (no nula)
     * @return lista inmutable de entradas filtradas por dificultad
     * @throws IllegalArgumentException si {@code dificultad} es nula
     * @throws IllegalStateException si ocurre un error de entrada/salida al leer el diccionario
     */
    public List<EntradaDiccionario> listarPorDificultad(Dificultad dificultad) {
        if (dificultad == null) {
            throw new IllegalArgumentException("La dificultad no puede ser nula");
        }
        try {
            return repositorioDiccionario.listarTodos().stream()
                    .filter(entrada -> entrada.dificultad() == dificultad)
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible leer el diccionario de palabras", ex);
        }
    }

    /**
     * Selecciona aleatoriamente una palabra filtrada por la dificultad indicada usando el generador interno.
     *
     * @param dificultad dificultad activa (no nula)
     * @return entrada seleccionada perteneciente a {@code dificultad}
     * @throws IllegalArgumentException si {@code dificultad} es nula
     * @throws IllegalStateException si no existen palabras para esa dificultad o falla la lectura
     */
    public EntradaDiccionario ejecutar(Dificultad dificultad) {
        return ejecutar(dificultad, generadorPorDefecto);
    }

    /**
     * Selecciona una palabra filtrada por la dificultad indicada usando la instancia {@link Random} provista.
     *
     * @param dificultad dificultad activa (no nula)
     * @param generadorAleatorio instancia de {@link Random} a emplear (no nula)
     * @return entrada seleccionada perteneciente a {@code dificultad}
     * @throws IllegalArgumentException si {@code dificultad} o {@code generadorAleatorio} son nulos
     * @throws IllegalStateException si no existen palabras para esa dificultad o falla la lectura
     */
    public EntradaDiccionario ejecutar(Dificultad dificultad, Random generadorAleatorio) {
        if (generadorAleatorio == null) {
            throw new IllegalArgumentException("generadorAleatorio no puede ser nulo");
        }
        List<EntradaDiccionario> candidatas = obtenerCandidatasNoVacias(dificultad);
        return candidatas.get(generadorAleatorio.nextInt(candidatas.size()));
    }

    /**
     * Selecciona una palabra filtrada por la dificultad indicada empleando el puerto {@link GeneradorAleatorio}.
     *
     * @param dificultad dificultad activa (no nula)
     * @param generador puerto de generacion aleatoria con soporte de semilla (no nulo)
     * @return entrada seleccionada perteneciente a {@code dificultad}
     * @throws IllegalArgumentException si {@code dificultad} o {@code generador} son nulos
     * @throws IllegalStateException si no existen palabras para esa dificultad o falla la lectura
     */
    public EntradaDiccionario ejecutarConGenerador(Dificultad dificultad, GeneradorAleatorio generador) {
        if (generador == null) {
            throw new IllegalArgumentException("generador no puede ser nulo");
        }
        List<EntradaDiccionario> candidatas = obtenerCandidatasNoVacias(dificultad);
        return candidatas.get(generador.siguienteEntero(candidatas.size()));
    }

    private List<EntradaDiccionario> obtenerCandidatasNoVacias(Dificultad dificultad) {
        List<EntradaDiccionario> candidatas = listarPorDificultad(dificultad);
        if (candidatas.isEmpty()) {
            throw new IllegalStateException(
                    "El diccionario no contiene palabras para la dificultad " + dificultad);
        }
        return candidatas;
    }
}
