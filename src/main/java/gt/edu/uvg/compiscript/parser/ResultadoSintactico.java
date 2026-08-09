package gt.edu.uvg.compiscript.parser;

import java.util.List;

/**
 * Resultado del análisis sintáctico. {@code arbol} es la representación en
 * texto (formato LISP, vía {@code toStringTree}) del árbol de derivación
 * generado por el Parser; sirve tanto para depuración por consola como para
 * alimentar la futura visualización en la interfaz gráfica.
 */
public record ResultadoSintactico(
        String arbol,
        List<ErrorSintactico> errores
) {
    public ResultadoSintactico {
        errores = List.copyOf(errores);
    }

    public boolean esValido() {
        return errores.isEmpty();
    }
}
