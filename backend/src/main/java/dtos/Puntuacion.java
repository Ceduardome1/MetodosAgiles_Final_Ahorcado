package dtos;

import java.util.Objects;

/**
 * Registro de una partida terminada para la tabla Top 10 (US-09).
 *
 * @param nombre nombre del jugador
 * @param palabra palabra de la partida
 * @param dificultad dificultad jugada
 * @param intentosUsados fallos cometidos
 * @param gano {@code true} si fue victoria
 * @param puntos puntaje calculado por el back (0 si perdio)
 */
public record Puntuacion(
        String nombre,
        String palabra,
        Dificultad dificultad,
        int intentosUsados,
        boolean gano,
        int puntos) {

    /**
     * Valida los datos obligatorios.
     */
    public Puntuacion {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(palabra, "palabra");
        Objects.requireNonNull(dificultad, "dificultad");
    }
}
