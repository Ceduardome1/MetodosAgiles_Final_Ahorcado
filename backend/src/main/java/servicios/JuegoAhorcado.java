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
import infraestructura.RepositorioPuntuacionesCsv;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import servicios.casosuso.ConfigurarDificultadUC;
import servicios.casosuso.ConfigurarJuegoUC;
import servicios.casosuso.EvaluarFinPartidaUC;
import servicios.casosuso.GestionarPuntuacionesUC;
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

    private final ConfigurarDificultadUC configurarDificultadUC;
    private final ConfigurarJuegoUC configurarJuegoUC;
    private final IniciarPartidaUC iniciarPartidaUC;
    private final ProcesarIntentoLetraUC procesarIntentoLetraUC;
    private final EvaluarFinPartidaUC evaluarFinPartidaUC;
    private final GestionarPuntuacionesUC gestionarPuntuacionesUC;
    private final GeneradorAleatorio generadorAleatorio;
    private ConfiguracionJuego configuracion;
    private EstadoPartida partidaActual;

    /**
     * Constructor publico sin parametros requerido por {@link java.util.ServiceLoader}.
     */
    public JuegoAhorcado() {
        this(new Dependencias(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                iniciarPartidaPorDefecto(),
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                puntuacionesPorDefecto()), null);
    }

    JuegoAhorcado(ConfigurarDificultadUC configurarDificultadUC) {
        this(new Dependencias(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaPorDefecto(),
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                puntuacionesPorDefecto()), null);
    }

    static JuegoAhorcado conSelector(SeleccionarPalabraUC seleccionarPalabraUC) {
        return new JuegoAhorcado(new Dependencias(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                IniciarPartidaUC.conSelector(seleccionarPalabraUC),
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                puntuacionesPorDefecto()), null);
    }

    static JuegoAhorcado conPuntuaciones(GestionarPuntuacionesUC gestionarPuntuacionesUC) {
        return new JuegoAhorcado(new Dependencias(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                iniciarPartidaPorDefecto(),
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                gestionarPuntuacionesUC), null);
    }

    static JuegoAhorcado conDependencias(
            IniciarPartidaUC iniciarPartidaUC,
            GestionarPuntuacionesUC gestionarPuntuacionesUC) {
        return new JuegoAhorcado(new Dependencias(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                gestionarPuntuacionesUC), null);
    }

    JuegoAhorcado(ConfigurarDificultadUC configurarDificultadUC, IniciarPartidaUC iniciarPartidaUC) {
        this(new Dependencias(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                puntuacionesPorDefecto()), null);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            IniciarPartidaUC iniciarPartidaUC,
            EstadoPartida partidaInicial) {
        this(new Dependencias(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                new ProcesarIntentoLetraUC(),
                new EvaluarFinPartidaUC(),
                puntuacionesPorDefecto()), partidaInicial);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            EstadoPartida partidaInicial) {
        this(new Dependencias(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                procesarIntentoLetraUC,
                new EvaluarFinPartidaUC(),
                puntuacionesPorDefecto()), partidaInicial);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            EvaluarFinPartidaUC evaluarFinPartidaUC,
            EstadoPartida partidaInicial) {
        this(new Dependencias(
                configurarDificultadUC,
                new ConfigurarJuegoUC(),
                iniciarPartidaUC,
                procesarIntentoLetraUC,
                evaluarFinPartidaUC,
                puntuacionesPorDefecto()), partidaInicial);
    }

    JuegoAhorcado(
            ConfigurarDificultadUC configurarDificultadUC,
            ConfigurarJuegoUC configurarJuegoUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            EvaluarFinPartidaUC evaluarFinPartidaUC,
            EstadoPartida partidaInicial) {
        this(new Dependencias(
                configurarDificultadUC,
                configurarJuegoUC,
                iniciarPartidaUC,
                procesarIntentoLetraUC,
                evaluarFinPartidaUC,
                puntuacionesPorDefecto()), partidaInicial);
    }

    private JuegoAhorcado(Dependencias dependencias, EstadoPartida partidaInicial) {
        this.configurarDificultadUC = dependencias.configurarDificultadUC();
        this.configurarJuegoUC = dependencias.configurarJuegoUC();
        this.iniciarPartidaUC = dependencias.iniciarPartidaUC();
        this.procesarIntentoLetraUC = dependencias.procesarIntentoLetraUC();
        this.evaluarFinPartidaUC = dependencias.evaluarFinPartidaUC();
        this.gestionarPuntuacionesUC = dependencias.gestionarPuntuacionesUC();
        this.generadorAleatorio = new GeneradorAleatorioSemilla();
        this.configuracion = ConfiguracionJuego.porDefecto();
        this.partidaActual = partidaInicial;
    }

    private static IniciarPartidaUC iniciarPartidaPorDefecto() {
        return IniciarPartidaUC.conSelector(new SeleccionarPalabraUC(new RepositorioDiccionarioArchivo()));
    }

    private static GestionarPuntuacionesUC puntuacionesPorDefecto() {
        return new GestionarPuntuacionesUC(new RepositorioPuntuacionesCsv());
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
    public Puntuacion guardarPuntuacion(String nombre) throws IOException {
        return gestionarPuntuacionesUC.guardar(partidaActual, nombre);
    }

    @Override
    public List<Puntuacion> obtenerTop10() throws IOException {
        return gestionarPuntuacionesUC.obtenerTop10();
    }

    private record Dependencias(
            ConfigurarDificultadUC configurarDificultadUC,
            ConfigurarJuegoUC configurarJuegoUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            EvaluarFinPartidaUC evaluarFinPartidaUC,
            GestionarPuntuacionesUC gestionarPuntuacionesUC) {

        private Dependencias {
            validarNoNulo(configurarDificultadUC, "configurarDificultadUC");
            validarNoNulo(configurarJuegoUC, "configurarJuegoUC");
            validarNoNulo(iniciarPartidaUC, "iniciarPartidaUC");
            validarNoNulo(procesarIntentoLetraUC, "procesarIntentoLetraUC");
            validarNoNulo(evaluarFinPartidaUC, "evaluarFinPartidaUC");
            validarNoNulo(gestionarPuntuacionesUC, "gestionarPuntuacionesUC");
        }

        private static void validarNoNulo(Object valor, String nombre) {
            if (valor == null) {
                throw new IllegalArgumentException(nombre + " no puede ser nulo");
            }
        }
    }
}
