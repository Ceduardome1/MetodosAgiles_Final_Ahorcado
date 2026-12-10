package dominio;

import java.util.Locale;

/**
 * Entidad inmutable de dominio que modela la palabra secreta y su mascara de progreso (US-02).
 *
 * <p>Cada letra alfabetica inicia oculta como {@code '_'}, mientras que los espacios y otros
 * caracteres no alfabeticos se muestran visibles sin enmascarar.</p>
 */
public final class PalabraOculta {

    private final String textoOriginal;
    private final boolean[] reveladas;

    /**
     * Crea una palabra oculta con todas sus letras alfabeticas inicialmente sin revelar.
     *
     * @param palabra texto de la palabra o frase secreta (no nulo, no vacio y con al menos una letra)
     * @throws IllegalArgumentException si {@code palabra} es nula, esta en blanco o no contiene letras
     */
    public PalabraOculta(String palabra) {
        if (palabra == null || palabra.isBlank()) {
            throw new IllegalArgumentException("La palabra secreta no puede ser nula ni estar vacia");
        }
        String limpia = palabra.trim().toUpperCase(Locale.ROOT);
        if (!contieneAlMenosUnaLetra(limpia)) {
            throw new IllegalArgumentException("La palabra secreta debe contener al menos una letra");
        }
        this.textoOriginal = limpia;
        this.reveladas = new boolean[limpia.length()];
    }

    private static boolean contieneAlMenosUnaLetra(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isLetter(texto.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve el texto original en mayusculas de la palabra secreta.
     *
     * @return palabra o frase secreta
     */
    public String textoOriginal() {
        return textoOriginal;
    }

    /**
     * Construye la representacion enmascarada con guiones bajos y caracteres visibles
     * separados por espacio simple (por ejemplo {@code "_ _ _ _"} para {@code "JAVA"}).
     *
     * @return mascara de progreso actual
     */
    public String progreso() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < textoOriginal.length(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            char caracter = textoOriginal.charAt(i);
            if (!Character.isLetter(caracter) || reveladas[i]) {
                sb.append(caracter);
            } else {
                sb.append('_');
            }
        }
        return sb.toString();
    }

    /**
     * Cantidad de posiciones alfabeticas ya reveladas por el jugador.
     *
     * @return numero de posiciones reveladas (inicia en 0)
     */
    public int aciertos() {
        int total = 0;
        for (int i = 0; i < textoOriginal.length(); i++) {
            if (Character.isLetter(textoOriginal.charAt(i)) && reveladas[i]) {
                total++;
            }
        }
        return total;
    }

    /**
     * Cantidad total de caracteres alfabeticos que deben descubrirse.
     *
     * @return total de letras ocultables en la palabra
     */
    public int longitudLetras() {
        int total = 0;
        for (int i = 0; i < textoOriginal.length(); i++) {
            if (Character.isLetter(textoOriginal.charAt(i))) {
                total++;
            }
        }
        return total;
    }

    /**
     * Indica si todas las letras alfabeticas de la palabra ya fueron descubiertas.
     *
     * @return {@code true} si no quedan letras ocultas
     */
    public boolean estaCompleta() {
        return aciertos() == longitudLetras();
    }
}
