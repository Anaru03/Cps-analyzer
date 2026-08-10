package gt.edu.uvg.compiscript.api.dto;

import java.util.List;

public record RespuestaAnalisis(
        boolean exitoso,
        int erroresLexicos,
        int erroresSintacticos,
        List<ErrorAnalisis> errores
) {
}