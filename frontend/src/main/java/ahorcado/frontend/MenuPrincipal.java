package ahorcado.frontend;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/**
 * Menu principal de la consola (US-01).
 *
 * <p>Muestra las 6 opciones, valida lo que escribe el jugador y repite el menu
 * hasta que elige Salir.</p>
 */
public final class MenuPrincipal {

    /** Encabezado del menu. */
    public static final String TITULO = "=== JUEGO DEL AHORCADO ===";
    /** Mensaje para una opcion que no existe (CP-02). */
    public static final String OPCION_NO_VALIDA = "Opción no válida. Escribe un número del 1 al 6.";
    /** Mensaje al salir (CP-03). */
    public static final String DESPEDIDA = "¡Gracias por jugar! Hasta luego.";

    private final BufferedReader entrada;
    private final PrintStream salida;

    /**
     * Crea el menu con la entrada y salida de consola.
     *
     * @param entrada de donde se leen las opciones (System.in en el juego real)
     * @param salida donde se escribe el menu (System.out en el juego real)
     */
    public MenuPrincipal(InputStream entrada, PrintStream salida) {
        this.entrada = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(entrada, "entrada"), StandardCharsets.UTF_8));
        this.salida = Objects.requireNonNull(salida, "salida");
    }

    /**
     * Texto del menu con sus opciones numeradas (CP-01).
     *
     * @return menu listo para imprimir
     */
    public static String textoMenu() {
        StringBuilder texto = new StringBuilder();
        texto.append(TITULO).append('\n');
        for (OpcionMenu opcion : OpcionMenu.values()) {
            texto.append(opcion.getNumero()).append(") ").append(opcion.getTexto()).append('\n');
        }
        return texto.toString();
    }

    /**
     * Muestra el menu y atiende opciones hasta que el jugador elige Salir
     * o se termina la entrada.
     */
    public void ejecutar() {
        while (true) {
            salida.print(textoMenu());
            salida.print("Elige una opción: ");
            String linea = leerLinea();
            if (linea == null) {
                salida.println();
                salida.println(DESPEDIDA);
                return;
            }
            Optional<OpcionMenu> opcion = OpcionMenu.desde(linea);
            if (opcion.isEmpty()) {
                salida.println(OPCION_NO_VALIDA);
            } else if (opcion.get() == OpcionMenu.SALIR) {
                salida.println(DESPEDIDA);
                return;
            } else {
                atender(opcion.get());
            }
        }
    }

    /**
     * Atiende una opcion distinta de Salir. Cada pantalla se conecta con el
     * backend (dtos.ServicioJuego) en su propia historia de usuario.
     *
     * @param opcion opcion elegida
     */
    private void atender(OpcionMenu opcion) {
        salida.println("[" + opcion.getTexto() + "] disponible próximamente.");
    }

    private String leerLinea() {
        try {
            return entrada.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
