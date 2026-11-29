package br.com.corteAqui.backend.domains.categoria.dto.response;

import br.com.corteAqui.backend.domains.servico.dto.response.ServicoResponseDTO;

import java.util.List;

public record CategoriaResponseDTO(
        Long id,
        String nome,
        String descricao,
        List<ServicoResponseDTO> servicos
) {
}
