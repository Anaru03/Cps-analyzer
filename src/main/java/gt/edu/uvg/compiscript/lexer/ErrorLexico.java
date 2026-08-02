package gt.edu.uvg.compiscript.lexer;

/**
 * Error producido cuando el Lexer no puede asociar un lexema con ninguna regla.
 * Las posiciones de línea y columna se reportan desde 1 para mostrarlas al usuario.
 */
public record ErrorLexico(
        int linea,
        int columna,
        String lexema,
        String descripcion
) {
}

