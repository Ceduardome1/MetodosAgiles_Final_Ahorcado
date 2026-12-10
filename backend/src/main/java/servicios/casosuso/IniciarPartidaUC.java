package servicios.casosuso;

import dominio.ConfiguracionJuego;
import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
import dominio.PalabraOculta;
import dtos.Dificultad;
import java.util.Random;
import servicios.puertos.GeneradorAleatorio;
import servicios.puertos.Repositorio;

/**
 * Orquestador del caso de uso US-02: seleccion de palabra segun dificultad e inicio limpio de partida.
 *
 * <p>Delega el filtrado y seleccion aleatoria al orquestador dedicado {@link SeleccionarPalabraUC}
 * (US-07, US-11), manteniendo Inversion de Dependencias (DIP) sobre {@link Repositorio} y
 * {@link GeneradorAleatorio}.</p>
 */
public final class IniciarPartidaUC {

    private final SeleccionarPalabraUC seleccionarPalabraUC;

    /**
     * Crea el orquestador con el repositorio de diccionario inyectado.
     *
     * @param repositorioDiccionario puerto de acceso a entradas del diccionario (no nulo)
     * @throws IllegalArgumentException si {@code repositorioDiccionario} es nulo
     */
    public IniciarPartidaUC(Repositorio<EntradaDiccionario, String> repositorioDiccionario) {
        this(new SeleccionarPalabraUC(repositorioDiccionario), true);
    }

    private IniciarPartidaUC(SeleccionarPalabraUC seleccionarPalabraUC, boolean validado) {
        if (!validado && seleccionarPalabraUC == null) {
            throw new IllegalArgumentException("seleccionarPalabraUC no puede ser nulo");
        }
        this.seleccionarPalabraUC = seleccionarPalabraUC;
    }

    /**
     * Crea el orquestador usando un caso de uso dedicado de seleccion de palabra (US-07).
     *
     * @param seleccionarPalabraUC orquestador de seleccion por dificultad (no nulo)
     * @return nueva instancia configurada con el selector provisto
     * @throws IllegalArgumentException si {@code seleccionarPalabraUC} es nulo
     */
    public static IniciarPartidaUC conSelector(SeleccionarPalabraUC seleccionarPalabraUC) {
        return new IniciarPartidaUC(seleccionarPalabraUC, false);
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
        EntradaDiccionario seleccionada = seleccionarPalabraUC.ejecutar(dificultadActiva);
        PalabraOculta palabraOculta = new PalabraOculta(seleccionada.palabra());
        return EstadoPartida.iniciar(palabraOculta, dificultadActiva);
    }

    /**
     * Selecciona una palabra acorde a la dificultad vigente empleando el generador aleatorio provisto
     * e inicializa un nuevo {@link EstadoPartida}.
     *
     * @param configuracion configuracion vigente de la sesion (no nula)
     * @param generadorAleatorio instancia de {@link Random} para la seleccion (no nula)
     * @return nuevo estado de partida limpio en {@code EN_CURSO}
     * @throws IllegalArgumentException si {@code configuracion} o {@code generadorAleatorio} son nulos
     * @throws IllegalStateException si no existen palabras para la dificultad activa o falla la lectura
     */
    public EstadoPartida ejecutar(ConfiguracionJuego configuracion, Random generadorAleatorio) {
        if (configuracion == null) {
            throw new IllegalArgumentException("La configuracion no puede ser nula");
        }
        Dificultad dificultadActiva = configuracion.dificultad();
        EntradaDiccionario seleccionada = seleccionarPalabraUC.ejecutar(dificultadActiva, generadorAleatorio);
        PalabraOculta palabraOculta = new PalabraOculta(seleccionada.palabra());
        return EstadoPartida.iniciar(palabraOculta, dificultadActiva);
    }

    /**
     * Selecciona una palabra acorde a la dificultad vigente empleando el puerto {@link GeneradorAleatorio}
     * configurable por semilla (US-11) e inicializa un nuevo {@link EstadoPartida}.
     *
     * @param configuracion configuracion vigente de la sesion (no nula)
     * @param generador puerto de generacion aleatoria configurable por semilla (no nulo)
     * @return nuevo estado de partida limpio en {@code EN_CURSO}
     * @throws IllegalArgumentException si {@code configuracion} o {@code generador} son nulos
     * @throws IllegalStateException si no existen palabras para la dificultad activa o falla la lectura
     */
    public EstadoPartida ejecutarConGenerador(ConfiguracionJuego configuracion, GeneradorAleatorio generador) {
        if (configuracion == null) {
            throw new IllegalArgumentException("La configuracion no puede ser nula");
        }
        Dificultad dificultadActiva = configuracion.dificultad();
        EntradaDiccionario seleccionada = seleccionarPalabraUC.ejecutarConGenerador(dificultadActiva, generador);
        PalabraOculta palabraOculta = new PalabraOculta(seleccionada.palabra());
        return EstadoPartida.iniciar(palabraOculta, dificultadActiva);
    }
}
