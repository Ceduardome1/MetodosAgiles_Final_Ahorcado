package servicios;

import dominio.ConfiguracionJuego;
import dominio.EstadoPartida;
import dtos.Dificultad;
import dtos.Puntuacion;
import dtos.ResultadoIntento;
import dtos.ServicioJuego;
import dtos.VistaPartida;
import infraestructura.GeneradorAleatorioSemilla;
import infraestructura.RepositorioDiccionarioArchivo;
import java.util.List;
import java.util.Optional;
import servicios.casosuso.ConfigurarDificultadUC;
import servicios.casosuso.ConfigurarJuegoUC;
import servicios.casosuso.EvaluarFinPartidaUC;
import servicios.casosuso.IniciarPartidaUC;
import servicios.casosuso.ProcesarIntentoLetraUC;
import servicios.casosuso.SeleccionarPalabraUC;
import servicios.puertos.GeneradorAleatorio;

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
    private final ConfigurarJuegoUC configurarJuegoUC;
    private final IniciarPartidaUC iniciarPartidaUC;
    private final ProcesarIntentoLetraUC procesarIntentoLetraUC;
    private final EvaluarFinPartidaUC evaluarFinPartidaUC;
    private final GeneradorAleatorio generadorAleatorio;
    private ConfiguracionJuego configuracion;
    private EstadoPartida partidaActual;

    /**
     * Constructor publico sin parametros requerido por {@link java.util.ServiceLoader}.
     */
    public JuegoAhorcado() {
        this(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                IniciarPartidaUC.conSelector(new SeleccionarPalabraUC(new RepositorioDiccionarioArchivo())),
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                null);
    }

    JuegoAhorcado(ConfigurarDificultadUC configurarDificultadUC) {
        this(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                IniciarPartidaUC.conSelector(new SeleccionarPalabraUC(new RepositorioDiccionarioArchivo())),
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                null);
    }

    static JuegoAhorcado conSelector(SeleccionarPalabraUC seleccionarPalabraUC) {
        return new JuegoAhorcado(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                IniciarPartidaUC.conSelector(seleccionarPalabraUC),
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                null);
    }

    JuegoAhorcado(ConfigurarDificultadUC configurarDificultadUC, IniciarPartidaUC iniciarPartidaUC) {
        this(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                null);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            IniciarPartidaUC iniciarPartidaUC,
            EstadoPartida partidaInicial) {
        this(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                partidaInicial);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            EstadoPartida partidaInicial) {
        this(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                procesarIntentoLetraUC,
                new EvaluarFinPartidaUC(),
                partidaInicial);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            EvaluarFinPartidaUC evaluarFinPartidaUC,
            EstadoPartida partidaInicial) {
        this(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                procesarIntentoLetraUC,
                evaluarFinPartidaUC,
                partidaInicial);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            ConfigurarJuegoUC configurarJuegoUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            EvaluarFinPartidaUC evaluarFinPartidaUC,
            EstadoPartida partidaInicial) {
        if (configurarDificultadUC == null) {
            throw new IllegalArgumentException("configurarDificultadUC no puede ser nulo");
        }
        if (configurarJuegoUC == null) {
            throw new IllegalArgumentException("configurarJuegoUC no puede ser nulo");
        }
        if (iniciarPartidaUC == null) {
            throw new IllegalArgumentException("iniciarPartidaUC no puede ser nulo");
        }
        if (procesarIntentoLetraUC == null) {
            throw new IllegalArgumentException("procesarIntentoLetraUC no puede ser nulo");
        }
        if (evaluarFinPartidaUC == null) {
            throw new IllegalArgumentException("evaluarFinPartidaUC no puede ser nulo");
        }
        this.configurarDificultadUC = configurarDificultadUC;
        this.configurarJuegoUC = configurarJuegoUC;
        this.iniciarPartidaUC = iniciarPartidaUC;
        this.procesarIntentoLetraUC = procesarIntentoLetraUC;
        this.evaluarFinPartidaUC = evaluarFinPartidaUC;
        this.generadorAleatorio = new GeneradorAleatorioSemilla();
        this.configuracion = ConfiguracionJuego.porDefecto();
        this.partidaActual = partidaInicial;
    }

    @Override
    public VistaPartida nuevaPartida() {
        partidaActual = iniciarPartidaUC.ejecutarConGenerador(configuracion, generadorAleatorio);
        return partidaActual.aVistaPartida();
    }

    @Override
    public ResultadoIntento intentarLetra(String entrada) {
        boolean normalizar = configurarJuegoUC.estaNormalizacionAcentosActiva(configuracion);
        ProcesarIntentoLetraUC.ResultadoProcesamiento resultado =
                procesarIntentoLetraUC.ejecutar(partidaActual, entrada, normalizar);
        partidaActual = evaluarFinPartidaUC.ejecutar(resultado.nuevoEstado());
        return resultado.resultado();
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
        return configurarJuegoUC.estaNormalizacionAcentosActiva(configuracion);
    }

    @Override
    public void setNormalizarAcentos(boolean activar) {
        configuracion = configurarJuegoUC.configurarNormalizacionAcentos(configuracion, activar);
    }

    @Override
    public Optional<Long> getSemilla() {
        return configurarJuegoUC.obtenerSemilla(configuracion);
    }

    @Override
    public void setSemilla(Long semilla) {
        configuracion = configurarJuegoUC.configurarSemilla(configuracion, semilla, generadorAleatorio);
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
