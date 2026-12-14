package cl.duoc.notariax.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FirmaRequest(
        @NotNull Long tramiteId,
        @NotBlank String tokenPin
) {
}
