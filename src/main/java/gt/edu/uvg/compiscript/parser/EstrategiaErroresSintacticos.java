package gt.edu.uvg.compiscript.parser;

import org.antlr.v4.runtime.DefaultErrorStrategy;
import org.antlr.v4.runtime.InputMismatchException;
import org.antlr.v4.runtime.NoViableAltException;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;
import org.antlr.v4.runtime.misc.IntervalSet;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Extiende la estrategia estándar de ANTLR para que los mensajes lleguen en
 * español y sean comprensibles para el usuario final.
 *
 * <p>La recuperación (inserción/eliminación de un token, sincronización con el
 * conjunto de tokens siguientes válidos y el modo pánico al reingresar a una
 * regla) se conserva sin cambios: es la estrategia probada de ANTLR para evitar
 * ciclos infinitos y para no reportar en cascada errores derivados de uno
 * anterior. Solo se sobrescriben los métodos que construyen el texto del
 * mensaje.</p>
 */
final class EstrategiaErroresSintacticos extends DefaultErrorStrategy {

    private static final int MAX_TOKENS_ESPERADOS = 6;

    @Override
    protected void reportNoViableAlternative(Parser recognizer, NoViableAltException e) {
        Token simbolo = e.getOffendingToken();
        String mensaje = "No se reconoce una estructura válida de Compiscript a partir de "
                + describirToken(recognizer, simbolo) + ".";
        recognizer.notifyErrorListeners(simbolo, mensaje, e);
    }

    @Override
    protected void reportInputMismatch(Parser recognizer, InputMismatchException e) {
        Token simbolo = e.getOffendingToken();
        String mensaje = "Se encontró " + describirToken(recognizer, simbolo)
                + " pero se esperaba " + describirConjunto(recognizer, e.getExpectedTokens()) + ".";
        recognizer.notifyErrorListeners(simbolo, mensaje, e);
    }

    @Override
    protected void reportUnwantedToken(Parser recognizer) {
        if (inErrorRecoveryMode(recognizer)) {
            return;
        }
        beginErrorCondition(recognizer);

        Token simbolo = recognizer.getCurrentToken();
        String mensaje = "Símbolo sobrante " + describirToken(recognizer, simbolo)
                + "; se esperaba " + describirConjunto(recognizer, getExpectedTokens(recognizer)) + ".";
        recognizer.notifyErrorListeners(simbolo, mensaje, null);
    }

    @Override
    protected void reportMissingToken(Parser recognizer) {
        if (inErrorRecoveryMode(recognizer)) {
            return;
        }
        beginErrorCondition(recognizer);

        Token simbolo = recognizer.getCurrentToken();
        String mensaje = "Falta " + describirConjunto(recognizer, getExpectedTokens(recognizer))
                + " antes de " + describirToken(recognizer, simbolo) + ".";
        recognizer.notifyErrorListeners(simbolo, mensaje, null);
    }

    private String describirToken(Parser recognizer, Token token) {
        if (token == null) {
            return "el fin del archivo";
        }
        if (token.getType() == Token.EOF) {
            return "el fin del archivo";
        }
        return "«" + token.getText() + "»";
    }

    private String describirConjunto(Parser recognizer, IntervalSet tipos) {
        if (tipos == null || tipos.isNil()) {
            return "otro símbolo";
        }
        Vocabulary vocabulario = recognizer.getVocabulary();
        Set<String> nombres = new LinkedHashSet<>();
        for (int tipo : tipos.toList()) {
            nombres.add(nombreAmigable(vocabulario, tipo));
            if (nombres.size() >= MAX_TOKENS_ESPERADOS) {
                break;
            }
        }
        String union = nombres.stream().collect(Collectors.joining(", "));
        if (tipos.size() > MAX_TOKENS_ESPERADOS) {
            union += ", entre otros";
        }
        return union;
    }

    private String nombreAmigable(Vocabulary vocabulario, int tipo) {
        if (tipo == Token.EOF) {
            return "el fin del archivo";
        }
        String literal = vocabulario.getLiteralName(tipo);
        if (literal != null) {
            // literal viene entre comillas simples propias de ANTLR, p. ej. '='
            return "«" + literal.substring(1, literal.length() - 1) + "»";
        }
        String simbolico = vocabulario.getSymbolicName(tipo);
        return switch (simbolico == null ? "" : simbolico) {
            case "Identifier" -> "un identificador";
            case "Literal" -> "un valor literal (número o cadena)";
            default -> simbolico != null ? simbolico : "un símbolo desconocido";
        };
    }
}
