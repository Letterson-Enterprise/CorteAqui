package br.com.corteAqui.backend.domains.barbeiro.dto.response;

public record BarbeiroResponseDTO(
        String nome,
        String sobreNome,
        String cpf
) {
}
