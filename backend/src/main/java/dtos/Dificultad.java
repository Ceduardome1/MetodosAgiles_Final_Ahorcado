package dtos;

/**
 * Niveles de dificultad y sus intentos permitidos (US-06).
 */
public enum Dificultad {
    /** Facil: 10 intentos. */
    FACIL("Fácil", 10),
    /** Media: 7 intentos. */
    MEDIA("Media", 7),
    /** Dificil: 5 intentos. */
    DIFICIL("Difícil", 5);

    private final String nombre;
    private final int intentos;

    Dificultad(String nombre, int intentos) {
        this.nombre = nombre;
        this.intentos = intentos;
    }

    /**
     * Nombre para mostrar en consola.
     *
     * @return por ejemplo "Fácil"
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Intentos permitidos en este nivel.
     *
     * @return 10, 7 o 5
     */
    public int getIntentos() {
        return intentos;
    }
}
