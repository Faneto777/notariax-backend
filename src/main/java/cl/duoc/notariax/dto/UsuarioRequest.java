package cl.duoc.notariax.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UsuarioRequest(
        @NotBlank String rut,
        @NotBlank String nombreCompleto,
        @NotBlank @Email String email,
        @NotBlank String password
) {
}
