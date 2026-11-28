package br.com.corteAqui.backend.papel.services;

import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.papel.model.Papel;
import br.com.corteAqui.backend.papel.repository.PapelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PapelService {
    @Autowired
    private PapelRepository papelRepository;

    public Papel encontrarPapel(Long id) {
        return papelRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                "Papel não encontrado.", "ERROR: Recurso não encontrado."
        ));
    }
}
