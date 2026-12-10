package dominio;

import dtos.Dificultad;
import dtos.EstadoJuego;
import dtos.VistaPartida;
import java.util.List;

/**
 * Estado inmutable de una partida del juego del Ahorcado (US-02).
 *
 * @param palabraOculta entidad de palabra secreta y mascara actual
 * @param dificultad dificultad activa con la que inicio la partida
 * @param intentosRestantes intentos restantes del jugador
 * @param letrasUsadas historial inmutable de letras propuestas validas
 * @param letrasFalladas historial inmutable de letras descartadas
 * @param estado estado del ciclo de vida ({@code EN_CURSO}, {@code GANADA} o {@code PERDIDA})
 * @param puntaje puntaje acumulado (0 mientras la partida no este ganada)
 */
public record EstadoPartida(
        PalabraOculta palabraOculta,
        Dificultad dificultad,
        int intentosRestantes,
        List<Character> letrasUsadas,
        List<Character> letrasFalladas,
        EstadoJuego estado,
        int puntaje) {

    /**
     * Valida invariantes del estado de partida y protege las colecciones mediante copias inmutables.
     */
    public EstadoPartida {
        validarNoNulo(palabraOculta, "palabraOculta");
        validarNoNulo(dificultad, "dificultad");
        validarNoNulo(letrasUsadas, "letrasUsadas");
        validarNoNulo(letrasFalladas, "letrasFalladas");
        validarNoNulo(estado, "estado");
        if (intentosRestantes < 0 || intentosRestantes > dificultad.getIntentos()) {
            throw new IllegalArgumentException("intentosRestantes fuera de rango para la dificultad");
        }
        if (puntaje < 0) {
            throw new IllegalArgumentException("puntaje no puede ser negativo");
        }
        letrasUsadas = List.copyOf(letrasUsadas);
        letrasFalladas = List.copyOf(letrasFalladas);
    }

    /**
     * Crea una partida nueva limpia en estado {@link EstadoJuego#EN_CURSO} con todos los intentos
     * correspondientes a la dificultad, cero aciertos y sin letras usadas.
     *
     * @param palabraOculta palabra secreta seleccionada (no nula)
     * @param dificultad dificultad activa (no nula)
     * @return nuevo estado de partida inicializado
     * @throws IllegalArgumentException si {@code palabraOculta} o {@code dificultad} son nulos
     */
    public static EstadoPartida iniciar(PalabraOculta palabraOculta, Dificultad dificultad) {
        validarNoNulo(dificultad, "dificultad");
        return new EstadoPartida(
                palabraOculta,
                dificultad,
                dificultad.getIntentos(),
                List.of(),
                List.of(),
                EstadoJuego.EN_CURSO,
                0);
    }

    /**
     * Proyecta el estado de dominio al DTO inmutable {@link VistaPartida}, manteniendo
     * {@code palabraSecreta} vacia mientras el estado sea {@link EstadoJuego#EN_CURSO}.
     *
     * @return instantanea observable para el consumidor
     */
    public VistaPartida aVistaPartida() {
        String palabraVisible = (estado == EstadoJuego.EN_CURSO) ? "" : palabraOculta.textoOriginal();
        return new VistaPartida(
                palabraOculta.progreso(),
                intentosRestantes,
                dificultad.getIntentos(),
                palabraOculta.aciertos(),
                letrasUsadas,
                letrasFalladas,
                estado,
                dificultad,
                palabraVisible,
                puntaje);
    }

    private static void validarNoNulo(Object valor, String nombre) {
        if (valor == null) {
            throw new IllegalArgumentException(nombre + " no puede ser nulo");
        }
    }
}
