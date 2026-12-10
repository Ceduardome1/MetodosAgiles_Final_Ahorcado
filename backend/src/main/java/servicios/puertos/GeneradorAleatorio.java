package servicios.puertos;

import java.util.Optional;

/**
 * Puerto de generacion aleatoria con soporte de semilla reproducible (US-11).
 *
 * <p>Permite invertir la dependencia entre los orquestadores de casos de uso y la
 * implementacion concreta basada en {@link java.util.Random} en {@code infraestructura.*}.</p>
 */
public interface GeneradorAleatorio {

    /**
     * Genera un entero pseudoaleatorio en el rango {@code [0, limite)}.
     *
     * @param limite cota superior exclusiva (debe ser mayor que cero)
     * @return entero en el rango {@code [0, limite)}
     * @throws IllegalArgumentException si {@code limite <= 0}
     */
    int siguienteEntero(int limite);

    /**
     * Configura una semilla determinista reiniciando la secuencia interna, o {@code null}
     * para operar en modo aleatorio estandar.
     *
     * @param semilla valor de semilla, o {@code null} para modo aleatorio
     */
    void configurarSemilla(Long semilla);

    /**
     * Devuelve la semilla configurada actualmente, o vacio si opera en modo aleatorio estandar.
     *
     * @return semilla vigente encapsulada en {@link Optional}
     */
    Optional<Long> obtenerSemilla();
}
