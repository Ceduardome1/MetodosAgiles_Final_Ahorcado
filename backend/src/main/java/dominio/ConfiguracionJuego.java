package dominio;

import dtos.Dificultad;

/**
 * Configuracion inmutable de la sesion de juego (US-06, US-08).
 *
 * @param dificultad nivel de dificultad vigente (no nulo; por defecto {@link Dificultad#MEDIA})
 * @param normalizarAcentos {@code true} si las vocales acentuadas equivalen a su vocal base (por defecto activa)
 */
public record ConfiguracionJuego(Dificultad dificultad, boolean normalizarAcentos) {

    /** Dificultad por defecto al inicializar el servicio ({@link Dificultad#MEDIA}, 7 intentos). */
    public static final Dificultad DIFICULTAD_POR_DEFECTO = Dificultad.MEDIA;

    /** Valor por defecto de la normalizacion de acentos ({@code true}, activa). */
    public static final boolean NORMALIZAR_ACENTOS_POR_DEFECTO = true;

    /**
     * Valida que la dificultad configurada no sea nula.
     */
    public ConfiguracionJuego {
        if (dificultad == null) {
            throw new IllegalArgumentException("La dificultad no puede ser nula");
        }
    }

    /**
     * Crea una configuracion con la dificultad indicada y la normalizacion de acentos por defecto.
     *
     * @param dificultad nivel de dificultad (no nulo)
     * @throws IllegalArgumentException si {@code dificultad} es {@code null}
     */
    public ConfiguracionJuego(Dificultad dificultad) {
        this(dificultad, NORMALIZAR_ACENTOS_POR_DEFECTO);
    }

    /**
     * Crea una configuracion inicial con la dificultad ({@link Dificultad#MEDIA}) y normalizacion por defecto.
     *
     * @return configuracion inicial inmutable
     */
    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(DIFICULTAD_POR_DEFECTO, NORMALIZAR_ACENTOS_POR_DEFECTO);
    }

    /**
     * Devuelve una nueva configuracion con la dificultad solicitada preservando el resto de opciones.
     *
     * @param nuevaDificultad nuevo nivel de dificultad (no nulo)
     * @return nueva instancia inmutable con la dificultad actualizada
     * @throws IllegalArgumentException si {@code nuevaDificultad} es {@code null}
     */
    public ConfiguracionJuego conDificultad(Dificultad nuevaDificultad) {
        return new ConfiguracionJuego(nuevaDificultad, normalizarAcentos);
    }

    /**
     * Devuelve una nueva configuracion con el modo de normalizacion de acentos actualizado (US-08).
     *
     * @param activar {@code true} para activar la normalizacion; {@code false} para modo estricto
     * @return nueva instancia inmutable con la normalizacion actualizada
     */
    public ConfiguracionJuego conNormalizarAcentos(boolean activar) {
        return new ConfiguracionJuego(dificultad, activar);
    }

    /**
     * Intentos maximos permitidos por la dificultad vigente.
     *
     * @return 10 ({@code FACIL}), 7 ({@code MEDIA}) o 5 ({@code DIFICIL})
     */
    public int intentosMaximos() {
        return dificultad.getIntentos();
    }
}
