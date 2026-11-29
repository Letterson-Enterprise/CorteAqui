package br.com.corteAqui.backend.domains.servico.dto.response;

public record ServicoResponseDTO(
        Long id,
        String nomeServico,
        double preco
) {
}
