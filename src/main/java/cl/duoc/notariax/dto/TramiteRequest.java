package cl.duoc.notariax.dto;

import jakarta.validation.constraints.NotBlank;

public record TramiteRequest(
        @NotBlank String rut,
        @NotBlank String tipoTramite,
        @NotBlank String antecedentes,
        Boolean documentoAdjunto
) {
}
