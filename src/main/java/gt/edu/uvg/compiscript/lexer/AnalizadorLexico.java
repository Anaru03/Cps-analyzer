package gt.edu.uvg.compiscript.lexer;

import gt.edu.uvg.compiscript.CompiscriptLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Fachada del Lexer generado por ANTLR.
 *
 * <p>ANTLR recupera los errores léxicos consumiendo la entrada que no coincide y
 * continúa buscando tokens. Esta clase reemplaza el listener de consola, fuerza el
 * recorrido completo y devuelve todos los tokens y errores encontrados.</p>
 */
public final class AnalizadorLexico {

    public ResultadoLexico analizar(Path archivo) throws IOException {
        validarExtension(archivo);
        return analizar(Files.readString(archivo));
    }

    public ResultadoLexico analizar(String codigoFuente) {
        CompiscriptLexer lexer = new CompiscriptLexer(CharStreams.fromString(codigoFuente));
        EscuchadorErroresLexicos escuchador = new EscuchadorErroresLexicos();
        lexer.removeErrorListeners();
        lexer.addErrorListener(escuchador);

        CommonTokenStream flujo = new CommonTokenStream(lexer);
        flujo.fill();

        Vocabulary vocabulario = lexer.getVocabulary();
        List<TokenReconocido> tokens = new ArrayList<>();
        for (Token token : flujo.getTokens()) {
            if (token.getType() != Token.EOF) {
                tokens.add(new TokenReconocido(
                        nombreToken(vocabulario, token.getType()),
                        token.getText(),
                        token.getLine(),
                        token.getCharPositionInLine() + 1
                ));
            }
        }

        return new ResultadoLexico(tokens, escuchador.getErrores());
    }

    private String nombreToken(Vocabulary vocabulario, int tipo) {
        String simbolico = vocabulario.getSymbolicName(tipo);
        if (simbolico != null) {
            return simbolico;
        }
        String literal = vocabulario.getLiteralName(tipo);
        return literal != null ? literal : Integer.toString(tipo);
    }

    private void validarExtension(Path archivo) {
        String nombre = archivo.getFileName().toString().toLowerCase();
        if (!nombre.endsWith(".cps")) {
            throw new IllegalArgumentException("El archivo de entrada debe tener extensión .cps.");
        }
    }
}

