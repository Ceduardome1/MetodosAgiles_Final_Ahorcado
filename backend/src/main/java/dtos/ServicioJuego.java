package dtos;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato entre el front (consola) y el back (logica del juego).
 *
 * <p>El front SOLO usa esta interfaz. El back la implementa en la clase
 * {@code JuegoAhorcado} del backend. Mientras el back no este listo,
 * el front puede probarse con una implementacion falsa (fake).</p>
 */
public interface ServicioJuego {

    // ----------------------------------------------------------- Partida

    /**
     * Inicia una partida nueva con la dificultad y configuracion actuales (US-02, US-07).
     *
     * @return estado inicial: todo en guiones, cero aciertos e intentos completos
     * @throws IllegalStateException si el diccionario no tiene palabras para la dificultad
     */
    VistaPartida nuevaPartida();

    /**
     * Procesa la letra que escribio el jugador (US-03, US-04, US-08).
     *
     * @param entrada texto tal cual lo capturo la consola (puede ser invalido)
     * @return resultado del intento; despues llamar a {@link #vistaActual()}
     * @throws IllegalStateException si no hay partida iniciada
     */
    ResultadoIntento intentarLetra(String entrada);

    /**
     * Estado actual de la partida para redibujar la pantalla.
     *
     * @return foto de la partida
     * @throws IllegalStateException si no hay partida iniciada
     */
    VistaPartida vistaActual();

    // ----------------------------------------------------- Configuracion

    /**
     * Dificultad que se usara en la siguiente partida (US-06).
     *
     * @return dificultad actual (por defecto MEDIA)
     */
    Dificultad getDificultad();

    /**
     * Cambia la dificultad de la siguiente partida (US-06).
     *
     * @param dificultad nueva dificultad (no nula)
     */
    void setDificultad(Dificultad dificultad);

    /**
     * Indica si la normalizacion de acentos esta activa (US-08).
     *
     * @return {@code true} si 'A' y 'Á' cuentan como la misma letra (por defecto activa)
     */
    boolean isNormalizarAcentos();

    /**
     * Activa o desactiva la normalizacion de acentos (US-08).
     *
     * @param activar {@code true} para activarla
     */
    void setNormalizarAcentos(boolean activar);

    /**
     * Semilla configurada para partidas reproducibles (US-11).
     *
     * @return la semilla, o vacio si la seleccion es aleatoria
     */
    Optional<Long> getSemilla();

    /**
     * Fija o quita la semilla (US-11).
     *
     * @param semilla numero de semilla, o {@code null} para seleccion aleatoria
     */
    void setSemilla(Long semilla);

    // ------------------------------------------------------ Puntuaciones

    /**
     * Guarda el resultado de la partida terminada (US-09).
     *
     * @param nombre nombre del jugador
     * @throws IllegalStateException si la partida no ha terminado
     * @throws IOException si no se pudo escribir el archivo
     */
    void guardarPuntuacion(String nombre) throws IOException;

    /**
     * Mejores 10 puntuaciones ordenadas de mayor a menor (US-09).
     *
     * @return lista de 0 a 10 elementos
     * @throws IOException si no se pudo leer el archivo
     */
    List<Puntuacion> top10() throws IOException;
}
