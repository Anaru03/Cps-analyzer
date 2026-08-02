package gt.edu.uvg.compiscript.lexer;

import java.util.List;

/** Resultado inmutable que puede consumir tanto la CLI como la futura interfaz gráfica. */
public record ResultadoLexico(
        List<TokenReconocido> tokens,
        List<ErrorLexico> errores
) {
    public ResultadoLexico {
        tokens = List.copyOf(tokens);
        errores = List.copyOf(errores);
    }

    public boolean esValido() {
        return errores.isEmpty();
    }
}

