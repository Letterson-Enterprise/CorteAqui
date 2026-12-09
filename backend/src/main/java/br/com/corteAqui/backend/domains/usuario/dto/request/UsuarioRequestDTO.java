package br.com.corteAqui.backend.domains.usuario.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
        @NotBlank(message = "É preciso definir o nome de usuário.") String nomeUsuario,

        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "Formato de e-mail inválido.")
        String email,

        @NotBlank(message = "É preciso definir a senha")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*\\W).*$",
                message = "A senha deve conter pelo menos uma letra maiúscula, um número e um caractere especial."
        )
        @Size(min = 8, message = "A senha deve ter, no mínimo, 8 caracteres")
        String senha
) {
}
