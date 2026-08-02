package gt.edu.uvg.compiscript.lexer;

/** Representación independiente de ANTLR para mostrar tokens en consola o GUI. */
public record TokenReconocido(
        String tipo,
        String lexema,
        int linea,
        int columna
) {
}

