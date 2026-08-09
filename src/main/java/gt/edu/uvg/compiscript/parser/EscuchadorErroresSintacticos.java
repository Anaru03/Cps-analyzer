package gt.edu.uvg.compiscript.parser;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reemplaza el listener de consola del Parser. Los mensajes que recibe ya
 * llegan en español y son inteligibles porque {@link EstrategiaErroresSintacticos}
 * los construye antes de notificar; este listener solo los empaqueta con su
 * posición y el lexema relacionado.
 */
final class EscuchadorErroresSintacticos extends BaseErrorListener {
    private final List<ErrorSintactico> errores = new ArrayList<>();

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e
    ) {
        String lexema = extraerLexema(offendingSymbol);
        errores.add(new ErrorSintactico(line, charPositionInLine + 1, lexema, msg));
    }

    List<ErrorSintactico> getErrores() {
        return Collections.unmodifiableList(errores);
    }

    private String extraerLexema(Object offendingSymbol) {
        if (offendingSymbol instanceof Token token) {
            if (token.getType() == Token.EOF) {
                return "<fin de archivo>";
            }
            String texto = token.getText();
            return texto == null ? "(desconocido)" : texto;
        }
        return "(desconocido)";
    }
}
