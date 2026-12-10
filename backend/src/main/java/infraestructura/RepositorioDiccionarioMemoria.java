package infraestructura;

import dominio.EntradaDiccionario;
import dtos.Dificultad;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import servicios.puertos.Repositorio;

/**
 * Implementacion temporal en memoria del puerto {@link Repositorio} para entradas de diccionario (US-02).
 *
 * <p>Sera reemplazada por la carga desde archivo externo {@code palabras.txt} en {@code US-07}.</p>
 */
public final class RepositorioDiccionarioMemoria implements Repositorio<EntradaDiccionario, String> {

    private static final List<EntradaDiccionario> CATALOGO_BASE = List.of(
            new EntradaDiccionario(Dificultad.FACIL, "CASA"),
            new EntradaDiccionario(Dificultad.FACIL, "SOL"),
            new EntradaDiccionario(Dificultad.FACIL, "GATO"),
            new EntradaDiccionario(Dificultad.FACIL, "LUNA"),
            new EntradaDiccionario(Dificultad.MEDIA, "JAVA"),
            new EntradaDiccionario(Dificultad.MEDIA, "LIBRO"),
            new EntradaDiccionario(Dificultad.MEDIA, "PERRO"),
            new EntradaDiccionario(Dificultad.MEDIA, "NUBE"),
            new EntradaDiccionario(Dificultad.DIFICIL, "ALGORITMO"),
            new EntradaDiccionario(Dificultad.DIFICIL, "ARQUITECTURA"),
            new EntradaDiccionario(Dificultad.DIFICIL, "COMPILADOR"),
            new EntradaDiccionario(Dificultad.DIFICIL, "ESTRUCTURA"));

    private final List<EntradaDiccionario> entradas;

    /**
     * Inicializa el repositorio con un catalogo base de palabras para las tres dificultades.
     */
    public RepositorioDiccionarioMemoria() {
        this(CATALOGO_BASE);
    }

    /**
     * Inicializa el repositorio con una lista especifica de entradas (util para pruebas unitarias).
     *
     * @param entradasIniciales lista de entradas iniciales (no nula)
     * @throws IllegalArgumentException si {@code entradasIniciales} es nula
     */
    public RepositorioDiccionarioMemoria(List<EntradaDiccionario> entradasIniciales) {
        if (entradasIniciales == null) {
            throw new IllegalArgumentException("La lista de entradas iniciales no puede ser nula");
        }
        this.entradas = new ArrayList<>(List.copyOf(entradasIniciales));
    }

    @Override
    public EntradaDiccionario guardar(EntradaDiccionario entidad) {
        if (entidad == null) {
            throw new IllegalArgumentException("La entrada a guardar no puede ser nula");
        }
        entradas.add(entidad);
        return entidad;
    }

    @Override
    public Optional<EntradaDiccionario> buscarPorId(String id) {
        String clave = normalizarClave(id);
        return entradas.stream()
                .filter(e -> e.palabra().equals(clave))
                .findFirst();
    }

    @Override
    public List<EntradaDiccionario> listarTodos() {
        return List.copyOf(entradas);
    }

    @Override
    public EntradaDiccionario actualizar(String id, EntradaDiccionario entidad) {
        String clave = normalizarClave(id);
        if (entidad == null) {
            throw new IllegalArgumentException("La entrada actualizada no puede ser nula");
        }
        for (int i = 0; i < entradas.size(); i++) {
            if (entradas.get(i).palabra().equals(clave)) {
                entradas.set(i, entidad);
                return entidad;
            }
        }
        throw new IllegalArgumentException("No existe una entrada para la palabra: " + clave);
    }

    @Override
    public boolean eliminarPorId(String id) {
        String clave = normalizarClave(id);
        return entradas.removeIf(e -> e.palabra().equals(clave));
    }

    private static String normalizarClave(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador de palabra no puede ser nulo ni vacio");
        }
        return id.trim().toUpperCase(Locale.ROOT);
    }
}
