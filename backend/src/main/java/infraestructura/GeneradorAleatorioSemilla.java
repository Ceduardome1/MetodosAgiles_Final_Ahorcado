package infraestructura;

import java.util.Optional;
import java.util.Random;
import servicios.puertos.GeneradorAleatorio;

/**
 * Adaptador de infraestructura basado en {@link Random} para seleccion reproducible
 * mediante semilla configurable ({@link Long}) o modo aleatorio estandar ({@code null}) (US-11).
 */
public final class GeneradorAleatorioSemilla implements GeneradorAleatorio {

    private Long semilla;
    private Random generador;

    /**
     * Crea el adaptador en modo aleatorio estandar (sin semilla fija).
     */
    public GeneradorAleatorioSemilla() {
        this(null);
    }

    /**
     * Crea el adaptador con la semilla inicial indicada.
     *
     * @param semilla semilla numerica determinista, o {@code null} para modo aleatorio estandar
     */
    public GeneradorAleatorioSemilla(Long semilla) {
        configurarSemilla(semilla);
    }

    @Override
    public int siguienteEntero(int limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("El limite debe ser mayor que cero");
        }
        return generador.nextInt(limite);
    }

    @Override
    public void configurarSemilla(Long nuevaSemilla) {
        this.semilla = nuevaSemilla;
        this.generador = (nuevaSemilla == null) ? new Random() : new Random(nuevaSemilla);
    }

    @Override
    public Optional<Long> obtenerSemilla() {
        return Optional.ofNullable(semilla);
    }
}
