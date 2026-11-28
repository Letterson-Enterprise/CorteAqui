package br.com.corteAqui.backend.categoria.dto.response;

import br.com.corteAqui.backend.servico.dto.response.ServicoResponseDTO;

import java.util.List;

public record CategoriaResponseDTO(
        Long id,
        String nome,
        String descricao,
        List<ServicoResponseDTO> servicos
) {
}
