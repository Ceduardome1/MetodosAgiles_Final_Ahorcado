package infraestructura;

import java.nio.file.Path;
import java.util.function.Function;

/**
 * Resuelve el directorio de datos externo del backend segun la variable de entorno
 * {@code AHORCADO_DATA_DIR}, utilizando la ruta relativa {@code data/} como respaldo local.
 */
public final class DirectorioDatosResolver {

    /** Nombre de la variable de entorno que define el directorio de datos (ej. {@code /app/data}). */
    public static final String VARIABLE_ENTORNO = "AHORCADO_DATA_DIR";

    /** Directorio relativo utilizado por defecto cuando {@code AHORCADO_DATA_DIR} no esta definida. */
    public static final String DIRECTORIO_POR_DEFECTO = "data";

    private final Function<String, String> proveedorEntorno;

    /**
     * Crea un resolvedor respaldado por {@link System#getenv(String)}.
     */
    public DirectorioDatosResolver() {
        this(System::getenv);
    }

    /**
     * Crea un resolvedor con un proveedor de entorno inyectable (util para pruebas aisladas).
     *
     * @param proveedorEntorno funcion que consulta variables de entorno por nombre (no nula)
     * @throws IllegalArgumentException si {@code proveedorEntorno} es nula
     */
    public DirectorioDatosResolver(Function<String, String> proveedorEntorno) {
        if (proveedorEntorno == null) {
            throw new IllegalArgumentException("proveedorEntorno no puede ser nulo");
        }
        this.proveedorEntorno = proveedorEntorno;
    }

    /**
     * Crea un resolvedor apuntando siempre a un directorio fijo.
     *
     * @param directorio ruta fija del directorio de datos (no nula)
     * @return resolvedor configurado para dicha ruta
     * @throws IllegalArgumentException si {@code directorio} es nulo
     */
    public static DirectorioDatosResolver conDirectorioFijo(Path directorio) {
        if (directorio == null) {
            throw new IllegalArgumentException("directorio no puede ser nulo");
        }
        String rutaTexto = directorio.toString();
        return new DirectorioDatosResolver(clave -> rutaTexto);
    }

    /**
     * Obtiene la ruta del directorio de datos vigente.
     *
     * @return ruta configurada en {@code AHORCADO_DATA_DIR} o {@code data/} por defecto
     */
    public Path resolverDirectorio() {
        String valor = proveedorEntorno.apply(VARIABLE_ENTORNO);
        if (valor == null || valor.isBlank()) {
            return Path.of(DIRECTORIO_POR_DEFECTO);
        }
        return Path.of(valor.trim());
    }

    /**
     * Resuelve la ruta de un archivo especifico dentro del directorio de datos vigente.
     *
     * @param nombreArchivo nombre del archivo (no nulo ni vacio)
     * @return ruta completa hacia el archivo dentro del directorio de datos
     * @throws IllegalArgumentException si {@code nombreArchivo} es nulo o esta en blanco
     */
    public Path resolverArchivo(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            throw new IllegalArgumentException("nombreArchivo no puede ser nulo ni estar vacio");
        }
        return resolverDirectorio().resolve(nombreArchivo.trim());
    }
}
