package gt.edu.uvg.compiscript.cli;

import gt.edu.uvg.compiscript.lexer.AnalizadorLexico;
import gt.edu.uvg.compiscript.lexer.ErrorLexico;
import gt.edu.uvg.compiscript.lexer.ResultadoLexico;
import gt.edu.uvg.compiscript.lexer.TokenReconocido;
import gt.edu.uvg.compiscript.parser.AnalizadorSintactico;
import gt.edu.uvg.compiscript.parser.ErrorSintactico;
import gt.edu.uvg.compiscript.parser.ResultadoSintactico;

import java.nio.file.Path;

/** Cliente de consola pequeño para probar el módulo mientras se desarrolla la GUI. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: mvn exec:java -Dexec.args=\"archivo.cps\"");
            System.exit(2);
        }

        try {
            ResultadoLexico resultado = new AnalizadorLexico().analizar(Path.of(args[0]));
            System.out.println("TOKENS");
            for (TokenReconocido token : resultado.tokens()) {
                System.out.printf(
                        "%-18s %-20s línea %d, columna %d%n",
                        token.tipo(), visible(token.lexema()), token.linea(), token.columna()
                );
            }

            if (resultado.esValido()) {
                System.out.println("\nAnálisis léxico completado sin errores.");
            } else {
                System.out.println("\nERRORES LÉXICOS");
                for (ErrorLexico error : resultado.errores()) {
                    System.out.printf(
                            "Línea %d, columna %d, lexema «%s»: %s%n",
                            error.linea(), error.columna(), visible(error.lexema()), error.descripcion()
                    );
                }
            }

            ResultadoSintactico resultadoSintactico = new AnalizadorSintactico().analizar(Path.of(args[0]));
            if (resultadoSintactico.esValido()) {
                System.out.println("\nAnálisis sintáctico completado sin errores.");
            } else {
                System.out.println("\nERRORES SINTÁCTICOS");
                for (ErrorSintactico error : resultadoSintactico.errores()) {
                    System.out.printf(
                            "Línea %d, columna %d, símbolo «%s»: %s%n",
                            error.linea(), error.columna(), visible(error.token()), error.descripcion()
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("No se pudo analizar el archivo: " + e.getMessage());
            System.exit(1);
        }
    }

    private static String visible(String texto) {
        return texto.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}

