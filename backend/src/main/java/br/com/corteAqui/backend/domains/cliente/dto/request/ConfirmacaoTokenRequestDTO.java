package br.com.corteAqui.backend.domains.cliente.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmacaoTokenRequestDTO(
        @NotBlank(message = "O token é obrigatório.")
        @Size(min = 6, max = 6, message = "O token deve conter 6 caracteres.")
        String token
) {
}
