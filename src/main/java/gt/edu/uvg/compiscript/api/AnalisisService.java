package gt.edu.uvg.compiscript.api;

import gt.edu.uvg.compiscript.api.dto.ErrorAnalisis;
import gt.edu.uvg.compiscript.api.dto.RespuestaAnalisis;
import gt.edu.uvg.compiscript.lexer.AnalizadorLexico;
import gt.edu.uvg.compiscript.lexer.ErrorLexico;
import gt.edu.uvg.compiscript.lexer.ResultadoLexico;
import gt.edu.uvg.compiscript.parser.AnalizadorSintactico;
import gt.edu.uvg.compiscript.parser.ErrorSintactico;
import gt.edu.uvg.compiscript.parser.ResultadoSintactico;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AnalisisService {

    private final AnalizadorLexico analizadorLexico = new AnalizadorLexico();
    private final AnalizadorSintactico analizadorSintactico = new AnalizadorSintactico();

    public RespuestaAnalisis analizar(String codigo) {

        ResultadoLexico resultadoLexico =
                analizadorLexico.analizar(codigo);

        ResultadoSintactico resultadoSintactico =
                analizadorSintactico.analizar(codigo);

        List<ErrorAnalisis> errores = new ArrayList<>();

        // Convertir errores léxicos
        for (ErrorLexico error : resultadoLexico.errores()) {
            errores.add(new ErrorAnalisis(
                    "LEXICO",
                    error.linea(),
                    error.columna(),
                    error.lexema(),
                    error.descripcion()
            ));
        }

        // Convertir errores sintácticos
        for (ErrorSintactico error : resultadoSintactico.errores()) {
            errores.add(new ErrorAnalisis(
                    "SINTACTICO",
                    error.linea(),
                    error.columna(),
                    error.token(),
                    error.descripcion()
            ));
        }

        int cantidadLexicos = resultadoLexico.errores().size();
        int cantidadSintacticos = resultadoSintactico.errores().size();

        boolean exitoso =
                cantidadLexicos == 0 &&
                cantidadSintacticos == 0;

        return new RespuestaAnalisis(
                exitoso,
                cantidadLexicos,
                cantidadSintacticos,
                errores
        );
    }
}