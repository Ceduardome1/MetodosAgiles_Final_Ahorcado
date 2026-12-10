package servicios.casosuso;

import dominio.EstadoPartida;

/**
 * Orquestador del caso de uso US-04: evaluacion automatica de fin de partida
 * por victoria ({@code GANADA}) o derrota ({@code PERDIDA}), habilitando la revelacion
 * de {@code palabraSecreta} y el calculo interno de puntaje al ganar.
 */
public final class EvaluarFinPartidaUC {

    /**
     * Evalua las condiciones de cierre sobre el estado de la partida.
     *
     * @param estadoActual estado actual de la partida en memoria
     * @return estado actualizado ({@code GANADA}, {@code PERDIDA} o {@code EN_CURSO} sin cambios)
     * @throws IllegalStateException si {@code estadoActual} es nulo (no hay partida iniciada)
     */
    public EstadoPartida ejecutar(EstadoPartida estadoActual) {
        if (estadoActual == null) {
            throw new IllegalStateException("No existe una partida iniciada");
        }
        return estadoActual.evaluarFin();
    }
}
