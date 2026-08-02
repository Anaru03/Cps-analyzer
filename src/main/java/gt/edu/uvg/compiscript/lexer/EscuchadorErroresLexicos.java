package gt.edu.uvg.compiscript.lexer;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.LexerNoViableAltException;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.misc.Interval;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Convierte los mensajes internos de ANTLR en errores comprensibles en español. */
final class EscuchadorErroresLexicos extends BaseErrorListener {
    private final List<ErrorLexico> errores = new ArrayList<>();

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e
    ) {
        String lexema = extraerLexema(recognizer, msg, e);
        errores.add(new ErrorLexico(
                line,
                charPositionInLine + 1,
                lexema,
                "Carácter o lexema no reconocido por el lenguaje Compiscript."
        ));
    }

    List<ErrorLexico> getErrores() {
        return Collections.unmodifiableList(errores);
    }

    private String extraerLexema(
            Recognizer<?, ?> recognizer,
            String mensajeAntlr,
            RecognitionException excepcion
    ) {
        if (recognizer instanceof Lexer lexer
                && excepcion instanceof LexerNoViableAltException error) {
            CharStream entrada = lexer.getInputStream();
            int inicio = error.getStartIndex();
            if (inicio >= 0 && inicio < entrada.size()) {
                return entrada.getText(Interval.of(inicio, inicio));
            }
        }

        int primeraComilla = mensajeAntlr.indexOf('\'');
        int ultimaComilla = mensajeAntlr.lastIndexOf('\'');
        if (primeraComilla >= 0 && ultimaComilla > primeraComilla) {
            return mensajeAntlr.substring(primeraComilla + 1, ultimaComilla)
                    .replace("\\n", "\\n")
                    .replace("\\r", "\\r")
                    .replace("\\t", "\\t");
        }
        return "(desconocido)";
    }
}
