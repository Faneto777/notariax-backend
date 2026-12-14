package cl.duoc.notariax.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RecuperarClaveRequest(
        @NotBlank @Email String email
) {
}
