package gt.edu.uvg.compiscript.lexer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalizadorLexicoTest {
    private final AnalizadorLexico analizador = new AnalizadorLexico();

    @Test
    void reconoceDeclaracionSolicitada() {
        ResultadoLexico resultado = analizador.analizar("let edad = 20;");

        assertTrue(resultado.errores().isEmpty());
        assertEquals(List.of("'let'", "Identifier", "'='", "Literal", "';'"),
                resultado.tokens().stream().map(TokenReconocido::tipo).toList());
        assertEquals(List.of("let", "edad", "=", "20", ";"),
                resultado.tokens().stream().map(TokenReconocido::lexema).toList());
    }

    @Test
    void reportaLineaColumnaLexemaYDescripcion() {
        ResultadoLexico resultado = analizador.analizar("let a = 5;\n@\nlet b = 10;");

        assertEquals(1, resultado.errores().size());
        ErrorLexico error = resultado.errores().get(0);
        assertEquals(2, error.linea());
        assertEquals(1, error.columna());
        assertEquals("@", error.lexema());
        assertTrue(error.descripcion().contains("no reconocido"));
    }

    @Test
    void seRecuperaYContinuaDespuesDeVariosErrores() {
        ResultadoLexico resultado = analizador.analizar(
                "let a = 5;\n@\nlet b = 10;\n&\nprint(b);"
        );

        assertEquals(List.of("@", "&"),
                resultado.errores().stream().map(ErrorLexico::lexema).toList());
        assertTrue(resultado.tokens().stream().anyMatch(
                token -> token.lexema().equals("b") && token.linea() == 3));
        assertTrue(resultado.tokens().stream().anyMatch(
                token -> token.lexema().equals("print") && token.linea() == 5));
    }

    @Test
    void ignoraEspaciosYComentarios() {
        ResultadoLexico resultado = analizador.analizar(
                "// comentario\nlet x = 1; /* comentario multilínea */"
        );

        assertTrue(resultado.errores().isEmpty());
        assertEquals(5, resultado.tokens().size());
    }
}
