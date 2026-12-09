package dtos;

import java.util.List;
import java.util.Objects;

/**
 * Foto de la partida que el back entrega al front para dibujar la pantalla.
 *
 * @param progreso palabra con guiones y letras reveladas, por ejemplo {@code "C A _ A"} (US-02)
 * @param intentosRestantes intentos que le quedan al jugador
 * @param intentosMaximos intentos totales segun la dificultad (10, 7 o 5)
 * @param letrasUsadas letras ya propuestas, en el orden en que se usaron
 * @param estado EN_CURSO, VICTORIA o DERROTA (US-04)
 * @param dificultad dificultad de la partida
 * @param palabraSecreta palabra completa; cadena vacia mientras la partida esta EN_CURSO
 */
public record VistaPartida(
        String progreso,
        int intentosRestantes,
        int intentosMaximos,
        List<Character> letrasUsadas,
        EstadoJuego estado,
        Dificultad dificultad,
        String palabraSecreta) {

    /**
     * Valida los datos y protege la lista de letras contra cambios.
     */
    public VistaPartida {
        Objects.requireNonNull(progreso, "progreso");
        Objects.requireNonNull(estado, "estado");
        Objects.requireNonNull(dificultad, "dificultad");
        letrasUsadas = List.copyOf(Objects.requireNonNull(letrasUsadas, "letrasUsadas"));
        palabraSecreta = palabraSecreta == null ? "" : palabraSecreta;
    }

    /**
     * Fallos cometidos; el front lo usa para avanzar el dibujo ASCII (US-05).
     *
     * @return intentos maximos menos intentos restantes
     */
    public int fallos() {
        return intentosMaximos - intentosRestantes;
    }

    /**
     * Indica si la partida ya termino.
     *
     * @return {@code true} en VICTORIA o DERROTA
     */
    public boolean terminada() {
        return estado != EstadoJuego.EN_CURSO;
    }
}
