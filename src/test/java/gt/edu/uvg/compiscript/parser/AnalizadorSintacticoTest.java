package gt.edu.uvg.compiscript.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalizadorSintacticoTest {
    private final AnalizadorSintactico analizador = new AnalizadorSintactico();

    @Test
    void aceptaUnIfValido() {
        ResultadoSintactico resultado = analizador.analizar(
                "let a: integer = 10;\n"
                        + "let b: integer = 5;\n"
                        + "if (a > b) {\n"
                        + "    print(a);\n"
                        + "}\n"
        );

        assertTrue(resultado.esValido());
        assertTrue(resultado.errores().isEmpty());
    }

    @Test
    void reportaParentesisFaltanteEnIfConLineaColumnaYDescripcion() {
        // if a > b { ... } : falta el '(' de apertura de la condición.
        ResultadoSintactico resultado = analizador.analizar(
                "if a > b {\n"
                        + "    print(a);\n"
                        + "}\n"
        );

        assertTrue(!resultado.esValido());
        ErrorSintactico primerError = resultado.errores().get(0);
        assertEquals(1, primerError.linea());
        assertTrue(primerError.descripcion().contains("("));
        assertTrue(!primerError.descripcion().isBlank());
    }

    @Test
    void seRecuperaDeUnIdentificadorFaltanteYContinua() {
        // 'let = 10;' no tiene identificador; el parser debe recuperarse
        // y seguir analizando las sentencias siguientes sin abortar.
        ResultadoSintactico resultado = analizador.analizar(
                "let = 10;\n"
                        + "let contador: integer = 0;\n"
                        + "print(contador);\n"
        );

        assertEquals(1, resultado.errores().size());
        assertEquals(1, resultado.errores().get(0).linea());
    }

    @Test
    void reportaVariosErroresSinCiclosInfinitosNiCascadasExcesivas() {
        ResultadoSintactico resultado = analizador.analizar(
                "let a = ;\n"
                        + "\n"
                        + "let b = 20;\n"
                        + "print(b);\n"
        );

        // Un único error: la recuperación estándar de ANTLR sincroniza en el
        // ';' que sigue y continúa el análisis con normalidad.
        assertEquals(1, resultado.errores().size());
        assertEquals(1, resultado.errores().get(0).linea());
    }

    @Test
    void noSeDetieneEnElPrimerErrorYReportaVariosEnUnaSolaEjecucion() {
        ResultadoSintactico resultado = analizador.analizar(
                "let x = 5\n"          // falta ';'
                        + "let y = 10\n" // falta ';'
                        + "print(x);\n"
        );

        assertTrue(resultado.errores().size() >= 2);
    }

    @Test
    void archivoVacioEsValido() {
        ResultadoSintactico resultado = analizador.analizar("");

        assertTrue(resultado.esValido());
    }
}
