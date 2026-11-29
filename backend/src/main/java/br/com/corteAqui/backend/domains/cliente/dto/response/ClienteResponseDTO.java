package br.com.corteAqui.backend.domains.cliente.dto.response;

public record ClienteResponseDTO(
        String nome,
        String sobreNome,
        String nomeUsuario,
        String email,
        String senha
) {
}
