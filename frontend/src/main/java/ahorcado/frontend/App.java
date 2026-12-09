package ahorcado.frontend;

/**
 * Punto de entrada del Juego del Ahorcado (modulo frontend).
 *
 * <p>Version base: solo muestra la bienvenida. El menu principal y la consola
 * se implementan en US-01 usando el contrato {@code dtos.ServicioJuego}.</p>
 */
public final class App {

    /** Version mostrada al iniciar. */
    public static final String VERSION = "1.0.0";

    private App() {
    }

    /**
     * Inicia la aplicacion de consola.
     *
     * @param args argumentos de linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        System.out.println("=== JUEGO DEL AHORCADO v" + VERSION + " ===");
        System.out.println("Equipo 2 - Metodos Agiles - ITC");
    }
}
