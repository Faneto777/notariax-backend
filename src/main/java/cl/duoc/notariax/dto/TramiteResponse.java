package cl.duoc.notariax.dto;

public record TramiteResponse(
        Long id,
        String rut,
        String tipoTramite,
        String antecedentes,
        Boolean documentoAdjunto,
        String estado,
        String fechaCreacion
) {
}
