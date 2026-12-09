package br.com.corteAqui.backend.domains.cliente.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(
        @NotBlank(message = "O nome é obrigatório.") String nome,
        @NotBlank(message = "O sobrenome é obrigatório.") String sobreNome
) {
}
