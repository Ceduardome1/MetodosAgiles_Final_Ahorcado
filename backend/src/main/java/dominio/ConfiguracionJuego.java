package dominio;

import dtos.Dificultad;

/**
 * Configuracion inmutable de la sesion de juego (US-06).
 *
 * @param dificultad nivel de dificultad vigente (no nulo; por defecto {@link Dificultad#MEDIA})
 */
public record ConfiguracionJuego(Dificultad dificultad) {

    /** Dificultad por defecto al inicializar el servicio ({@link Dificultad#MEDIA}, 7 intentos). */
    public static final Dificultad DIFICULTAD_POR_DEFECTO = Dificultad.MEDIA;

    /**
     * Valida que la dificultad configurada no sea nula.
     */
    public ConfiguracionJuego {
        if (dificultad == null) {
            throw new IllegalArgumentException("La dificultad no puede ser nula");
        }
    }

    /**
     * Crea una configuracion inicial con la dificultad por defecto ({@link Dificultad#MEDIA}).
     *
     * @return configuracion inicial inmutable
     */
    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(DIFICULTAD_POR_DEFECTO);
    }

    /**
     * Devuelve una nueva configuracion con la dificultad solicitada sin alterar la actual.
     *
     * @param nuevaDificultad nuevo nivel de dificultad (no nulo)
     * @return nueva instancia inmutable con la dificultad actualizada
     * @throws IllegalArgumentException si {@code nuevaDificultad} es {@code null}
     */
    public ConfiguracionJuego conDificultad(Dificultad nuevaDificultad) {
        return new ConfiguracionJuego(nuevaDificultad);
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
