package gt.edu.uvg.compiscript.parser;

import gt.edu.uvg.compiscript.CompiscriptLexer;
import gt.edu.uvg.compiscript.CompiscriptParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fachada del Parser generado por ANTLR.
 *
 * <p>El punto de entrada de la gramática es {@code program}, que acepta cero o
 * más sentencias hasta EOF. Esta clase reemplaza el listener de consola por
 * {@link EscuchadorErroresSintacticos} y la estrategia de errores por defecto
 * por {@link EstrategiaErroresSintacticos}, fuerza el recorrido completo del
 * archivo y devuelve todos los errores sintácticos encontrados en una sola
 * ejecución, sin detenerse en el primero.</p>
 */
public final class AnalizadorSintactico {

    public ResultadoSintactico analizar(Path archivo) throws IOException {
        validarExtension(archivo);
        return analizar(Files.readString(archivo));
    }

    public ResultadoSintactico analizar(String codigoFuente) {
        CompiscriptLexer lexer = new CompiscriptLexer(CharStreams.fromString(codigoFuente));
        // Los errores léxicos los reporta AnalizadorLexico; aquí solo interesa
        // el análisis sintáctico, así que se silencia la consola del Lexer.
        lexer.removeErrorListeners();

        CommonTokenStream flujo = new CommonTokenStream(lexer);
        CompiscriptParser parser = new CompiscriptParser(flujo);

        EscuchadorErroresSintacticos escuchador = new EscuchadorErroresSintacticos();
        parser.removeErrorListeners();
        parser.addErrorListener(escuchador);
        parser.setErrorHandler(new EstrategiaErroresSintacticos());

        ParseTree arbol = parser.program();

        return new ResultadoSintactico(arbol.toStringTree(parser), escuchador.getErrores());
    }

    private void validarExtension(Path archivo) {
        String nombre = archivo.getFileName().toString().toLowerCase();
        if (!nombre.endsWith(".cps")) {
            throw new IllegalArgumentException("El archivo de entrada debe tener extensión .cps.");
        }
    }
}
