package br.com.corteAqui.backend.servico.dto.response;

public record ServicoResponseDTO(
        Long id,
        String nomeServico,
        double preco
) {
}
