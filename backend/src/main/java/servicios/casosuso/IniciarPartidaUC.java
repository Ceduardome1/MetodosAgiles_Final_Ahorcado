package servicios.casosuso;

import dominio.ConfiguracionJuego;
import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
import dominio.PalabraOculta;
import dtos.Dificultad;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import servicios.puertos.Repositorio;

/**
 * Orquestador del caso de uso US-02: seleccion de palabra segun dificultad e inicio limpio de partida.
 *
 * <p>Depende exclusivamente del puerto {@link Repositorio} siguiendo Inversion de Dependencias (DIP).</p>
 */
public final class IniciarPartidaUC {

    private final Repositorio<EntradaDiccionario, String> repositorioDiccionario;
    private final Random generadorAleatorio;

    /**
     * Crea el orquestador con el repositorio de diccionario inyectado.
     *
     * @param repositorioDiccionario puerto de acceso a entradas del diccionario (no nulo)
     * @throws IllegalArgumentException si {@code repositorioDiccionario} es nulo
     */
    public IniciarPartidaUC(Repositorio<EntradaDiccionario, String> repositorioDiccionario) {
        if (repositorioDiccionario == null) {
            throw new IllegalArgumentException("repositorioDiccionario no puede ser nulo");
        }
        this.repositorioDiccionario = repositorioDiccionario;
        this.generadorAleatorio = new Random();
    }

    /**
     * Selecciona una palabra acorde a la dificultad vigente e inicializa un nuevo {@link EstadoPartida}.
     *
     * @param configuracion configuracion vigente de la sesion (no nula)
     * @return nuevo estado de partida limpio en {@code EN_CURSO}
     * @throws IllegalArgumentException si {@code configuracion} es nula
     * @throws IllegalStateException si no existen palabras para la dificultad activa o falla la lectura
     */
    public EstadoPartida ejecutar(ConfiguracionJuego configuracion) {
        if (configuracion == null) {
            throw new IllegalArgumentException("La configuracion no puede ser nula");
        }
        Dificultad dificultadActiva = configuracion.dificultad();
        List<EntradaDiccionario> entradas = leerEntradas();
        List<EntradaDiccionario> candidatas = entradas.stream()
                .filter(e -> e.dificultad() == dificultadActiva)
                .toList();
        if (candidatas.isEmpty()) {
            throw new IllegalStateException(
                    "El diccionario no contiene palabras para la dificultad " + dificultadActiva);
        }
        EntradaDiccionario seleccionada = candidatas.get(generadorAleatorio.nextInt(candidatas.size()));
        PalabraOculta palabraOculta = new PalabraOculta(seleccionada.palabra());
        return EstadoPartida.iniciar(palabraOculta, dificultadActiva);
    }

    private List<EntradaDiccionario> leerEntradas() {
        try {
            return repositorioDiccionario.listarTodos();
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible leer el diccionario de palabras", ex);
        }
    }
}
