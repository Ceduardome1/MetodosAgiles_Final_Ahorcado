package servicios;

import dominio.ConfiguracionJuego;
import dtos.Dificultad;
import dtos.Puntuacion;
import dtos.ResultadoIntento;
import dtos.ServicioJuego;
import dtos.VistaPartida;
import java.util.List;
import java.util.Optional;
import servicios.casosuso.ConfigurarDificultadUC;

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
    private ConfiguracionJuego configuracion;

    /**
     * Constructor publico sin parametros requerido por {@link java.util.ServiceLoader}.
     */
    public JuegoAhorcado() {
        this(new ConfigurarDificultadUC());
    }

    JuegoAhorcado(ConfigurarDificultadUC configurarDificultadUC) {
        if (configurarDificultadUC == null) {
            throw new IllegalArgumentException("configurarDificultadUC no puede ser nulo");
        }
        this.configurarDificultadUC = configurarDificultadUC;
        this.configuracion = ConfiguracionJuego.porDefecto();
    }

    @Override
    public VistaPartida nuevaPartida() {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public ResultadoIntento intentarLetra(String entrada) {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public VistaPartida vistaActual() {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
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
