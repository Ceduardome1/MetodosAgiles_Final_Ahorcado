package servicios.casosuso;

import dominio.EstadoPartida;
import dtos.EstadoJuego;
import dtos.ResultadoIntento;
import java.util.Locale;

/**
 * Orquestador del caso de uso US-03: validacion de letras, control de repetidas,
 * revelado de posiciones coincidentes y descuento de intentos en fallos.
 */
public final class ProcesarIntentoLetraUC {

    /**
     * Resultado inmutable de evaluar un intento de letra sobre una partida.
     *
     * @param nuevoEstado estado resultante de la partida (sin cambios si es invalida, repetida o terminada)
     * @param resultado clasificacion del intento para el consumidor SPI
     */
    public record ResultadoProcesamiento(EstadoPartida nuevoEstado, ResultadoIntento resultado) {

        /**
         * Valida que los campos del resultado no sean nulos.
         */
        public ResultadoProcesamiento {
            if (nuevoEstado == null) {
                throw new IllegalArgumentException("nuevoEstado no puede ser nulo");
            }
            if (resultado == null) {
                throw new IllegalArgumentException("resultado no puede ser nulo");
            }
        }
    }

    /**
     * Evalua la entrada del jugador y genera el nuevo estado de partida junto con su {@link ResultadoIntento}.
     *
     * @param estadoActual estado actual de la partida en memoria
     * @param entrada texto introducido por el jugador (puede ser nulo o invalido)
     * @return nuevo estado inmutable y resultado del intento
     * @throws IllegalStateException si {@code estadoActual} es nulo (no hay partida iniciada)
     */
    public ResultadoProcesamiento ejecutar(EstadoPartida estadoActual, String entrada) {
        if (estadoActual == null) {
            throw new IllegalStateException("No existe una partida iniciada");
        }
        if (estadoActual.estado() != EstadoJuego.EN_CURSO) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.PARTIDA_TERMINADA);
        }
        if (entrada == null || entrada.length() != 1) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.INVALIDA);
        }
        char letra = entrada.toUpperCase(Locale.ROOT).charAt(0);
        if (!esLetraAlfabeticaValida(letra)) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.INVALIDA);
        }
        if (estadoActual.yaFueUsada(letra)) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.REPETIDA);
        }
        if (estadoActual.palabraOculta().contieneLetra(letra)) {
            EstadoPartida actualizado = estadoActual.registrarAcierto(letra);
            return new ResultadoProcesamiento(actualizado, ResultadoIntento.ACIERTO);
        }
        EstadoPartida actualizado = estadoActual.registrarFallo(letra);
        return new ResultadoProcesamiento(actualizado, ResultadoIntento.FALLO);
    }

    private static boolean esLetraAlfabeticaValida(char letra) {
        return (letra >= 'A' && letra <= 'Z')
                || letra == 'Ñ'
                || letra == 'Á'
                || letra == 'É'
                || letra == 'Í'
                || letra == 'Ó'
                || letra == 'Ú'
                || letra == 'Ü';
    }
}
