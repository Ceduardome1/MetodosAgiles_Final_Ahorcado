package servicios.casosuso;

import dominio.ConfiguracionJuego;

/**
 * Orquestador del caso de uso US-08 (y futuras opciones de configuracion):
 * consulta y actualizacion de la normalizacion configurable de acentos.
 */
public final class ConfigurarJuegoUC {

    /**
     * Activa o desactiva la normalizacion de acentos devolviendo una nueva configuracion inmutable.
     *
     * @param actual configuracion vigente (no nula)
     * @param activar {@code true} para activar normalizacion; {@code false} para comparacion exacta
     * @return nueva configuracion con la opcion actualizada
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public ConfiguracionJuego configurarNormalizacionAcentos(ConfiguracionJuego actual, boolean activar) {
        validarConfiguracion(actual);
        return actual.conNormalizarAcentos(activar);
    }

    /**
     * Consulta si la normalizacion de acentos se encuentra activa en la configuracion vigente.
     *
     * @param actual configuracion vigente (no nula)
     * @return {@code true} si la normalizacion esta activada
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public boolean estaNormalizacionAcentosActiva(ConfiguracionJuego actual) {
        validarConfiguracion(actual);
        return actual.normalizarAcentos();
    }

    private static void validarConfiguracion(ConfiguracionJuego actual) {
        if (actual == null) {
            throw new IllegalArgumentException("La configuracion actual no puede ser nula");
        }
    }
}
