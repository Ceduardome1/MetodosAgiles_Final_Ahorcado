package mx.itc.ahorcado;

/**
 * Punto de entrada del Juego del Ahorcado.
 *
 * <p>Version base del proyecto: solo muestra la bienvenida. El menu principal
 * se implementa en US-01 (rama feature/us-01-menu).</p>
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
