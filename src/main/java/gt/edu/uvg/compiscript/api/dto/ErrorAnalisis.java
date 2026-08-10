package gt.edu.uvg.compiscript.api.dto;

public record ErrorAnalisis(
        String tipo,
        int linea,
        int columna,
        String simbolo,
        String descripcion
) {
}