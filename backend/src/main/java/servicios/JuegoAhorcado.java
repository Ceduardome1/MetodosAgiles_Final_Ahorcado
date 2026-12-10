package servicios;

import dominio.ConfiguracionJuego;
import dominio.EstadoPartida;
import dtos.Dificultad;
import dtos.Puntuacion;
import dtos.ResultadoIntento;
import dtos.ServicioJuego;
import dtos.VistaPartida;
import infraestructura.RepositorioDiccionarioMemoria;
import java.util.List;
import java.util.Optional;
import servicios.casosuso.ConfigurarDificultadUC;
import servicios.casosuso.IniciarPartidaUC;

/**
 * Fachada SPI de la capa de negocio ({@link ServicioJuego}) descubierta via {@link java.util.ServiceLoader}.
 *
 * <p>Delega cada historia de usuario a su orquestador de caso de uso dedicado en
 * {@code servicios.casosuso.*}, manteniendo separadas las reglas de dominio de la interfaz SPI.</p>
 */
public class JuegoAhorcado implements ServicioJuego {

    private static final String MENSAJE_NO_IMPLEMENTADO =
            "Operacion pendiente de implementacion en historias posteriores";

    private final ConfigurarDificultadUC configurarDificultadUC;
    private final IniciarPartidaUC iniciarPartidaUC;
    private ConfiguracionJuego configuracion;
    private EstadoPartida partidaActual;

    /**
     * Constructor publico sin parametros requerido por {@link java.util.ServiceLoader}.
     */
    public JuegoAhorcado() {
        this(new ConfigurarDificultadUC(), new IniciarPartidaUC(new RepositorioDiccionarioMemoria()));
    }

    JuegoAhorcado(ConfigurarDificultadUC configurarDificultadUC) {
        this(configurarDificultadUC, new IniciarPartidaUC(new RepositorioDiccionarioMemoria()));
    }

    JuegoAhorcado(ConfigurarDificultadUC configurarDificultadUC, IniciarPartidaUC iniciarPartidaUC) {
        this(configurarDificultadUC, iniciarPartidaUC, null);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            IniciarPartidaUC iniciarPartidaUC,
            EstadoPartida partidaInicial) {
        if (configurarDificultadUC == null) {
            throw new IllegalArgumentException("configurarDificultadUC no puede ser nulo");
        }
        if (iniciarPartidaUC == null) {
            throw new IllegalArgumentException("iniciarPartidaUC no puede ser nulo");
        }
        this.configurarDificultadUC = configurarDificultadUC;
        this.iniciarPartidaUC = iniciarPartidaUC;
        this.configuracion = ConfiguracionJuego.porDefecto();
        this.partidaActual = partidaInicial;
    }

    @Override
    public VistaPartida nuevaPartida() {
        partidaActual = iniciarPartidaUC.ejecutar(configuracion);
        return partidaActual.aVistaPartida();
    }

    @Override
    public ResultadoIntento intentarLetra(String entrada) {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public VistaPartida vistaActual() {
        if (partidaActual == null) {
            throw new IllegalStateException("No existe una partida iniciada");
        }
        return partidaActual.aVistaPartida();
    }

    @Override
    public Dificultad getDificultad() {
        return configurarDificultadUC.obtenerActual(configuracion);
    }

    @Override
    public void setDificultad(Dificultad dificultad) {
        configuracion = configurarDificultadUC.ejecutar(configuracion, dificultad);
    }

    @Override
    public boolean isNormalizarAcentos() {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public void setNormalizarAcentos(boolean activar) {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public Optional<Long> getSemilla() {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public void setSemilla(Long semilla) {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public Puntuacion guardarPuntuacion(String nombre) {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public List<Puntuacion> obtenerTop10() {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }
}
