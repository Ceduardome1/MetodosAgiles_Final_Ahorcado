package ahorcado.frontend;

/**
 * Punto de entrada del Juego del Ahorcado (modulo frontend).
 */
public final class App {

    /** Version mostrada al iniciar. */
    public static final String VERSION = "1.0.0";

    private App() {
    }

    /**
     * Inicia la aplicacion de consola mostrando el menu principal (US-01).
     *
     * @param args argumentos de linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        System.out.println("Juego del Ahorcado v" + VERSION + " - Equipo 2 - Metodos Agiles - ITC");
        new MenuPrincipal(System.in, System.out).ejecutar();
    }
}
