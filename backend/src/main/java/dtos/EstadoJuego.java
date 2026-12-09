package dtos;

/**
 * Situacion de la partida (US-04).
 */
public enum EstadoJuego {
    /** La partida sigue: el jugador puede proponer letras. */
    EN_CURSO,
    /** El jugador adivino todas las letras. */
    VICTORIA,
    /** El jugador se quedo sin intentos. */
    DERROTA
}
