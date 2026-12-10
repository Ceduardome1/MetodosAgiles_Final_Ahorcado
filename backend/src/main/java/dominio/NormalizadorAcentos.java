package dominio;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Utilitario puro de dominio para normalizacion canonica de acentos en letras (US-08).
 *
 * <p>Cuando la normalizacion esta activa, las vocales con tilde o dieresis
 * ({@code Á, É, Í, Ó, Ú, Ü}) se proyectan a su vocal base ({@code A, E, I, O, U}),
 * preservando explicitamente la letra {@code Ñ} con identidad propia ({@code Ñ != N}).</p>
 */
public final class NormalizadorAcentos {

    private static final Pattern MARCAS_DIACRITICAS = Pattern.compile("\\p{M}+");

    private NormalizadorAcentos() {
    }

    /**
     * Convierte una letra a su forma canonica en mayusculas sin tildes ni dieresis,
     * preservando la letra {@code Ñ} sin degradarla a {@code N}.
     *
     * @param letra caracter alfabetico a normalizar
     * @return caracter normalizado en mayusculas
     */
    public static char normalizar(char letra) {
        char mayuscula = Character.toUpperCase(letra);
        if (mayuscula == 'Ñ') {
            return 'Ñ';
        }
        String descompuesto = Normalizer.normalize(String.valueOf(mayuscula), Normalizer.Form.NFD);
        String sinDiacriticos = MARCAS_DIACRITICAS.matcher(descompuesto).replaceAll("");
        if (sinDiacriticos.isEmpty()) {
            return mayuscula;
        }
        return sinDiacriticos.charAt(0);
    }

    /**
     * Calcula la clave de comparacion de una letra segun el modo de normalizacion vigente.
     *
     * @param letra caracter a evaluar
     * @param normalizarAcentos {@code true} para equiparar vocales acentuadas con su vocal base;
     *                          {@code false} para comparacion exacta insensible solo a mayusculas
     * @return clave de comparacion en mayusculas
     */
    public static char claveComparacion(char letra, boolean normalizarAcentos) {
        if (normalizarAcentos) {
            return normalizar(letra);
        }
        return Character.toUpperCase(letra);
    }

    /**
     * Indica si dos letras son equivalentes bajo la configuracion de normalizacion dada.
     *
     * @param primera primera letra a comparar
     * @param segunda segunda letra a comparar
     * @param normalizarAcentos {@code true} para normalizar acentos; {@code false} para comparacion exacta
     * @return {@code true} si ambas letras producen la misma clave de comparacion
     */
    public static boolean sonEquivalentes(char primera, char segunda, boolean normalizarAcentos) {
        return claveComparacion(primera, normalizarAcentos) == claveComparacion(segunda, normalizarAcentos);
    }
}
