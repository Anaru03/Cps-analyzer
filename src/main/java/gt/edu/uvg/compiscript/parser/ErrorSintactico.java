package gt.edu.uvg.compiscript.parser;

/**
 * Error producido cuando la secuencia de tokens no forma una estructura válida
 * del lenguaje Compiscript. Las posiciones de línea y columna se reportan desde
 * 1 para mostrarlas al usuario.
 */
public record ErrorSintactico(
        int linea,
        int columna,
        String token,
        String descripcion
) {
}
