package br.com.corteAqui.backend.domains.barbeiro.services;

import br.com.corteAqui.backend.domains.barbeiro.dto.request.BarbeiroRequestDTO;
import br.com.corteAqui.backend.domains.barbeiro.dto.response.BarbeiroResponseDTO;
import br.com.corteAqui.backend.domains.usuario.dto.request.UsuarioRequestDTO;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.domains.barbeiro.model.Barbeiro;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.barbeiro.repository.BarbeiroRepository;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BarbeiroService {

    @Autowired
    private BarbeiroRepository barbeiroRepository;

    @Autowired
    private UsuarioService usuarioService;

    public void cadastrarBarbeiro(BarbeiroRequestDTO barbeiro) {
        Usuario novoUsuarioBarbeiro = usuarioService.registrarUsuario(barbeiro);

        Barbeiro novobarbeiro = new Barbeiro();
        novobarbeiro.setNome(barbeiro.nome());
        novobarbeiro.setSobreNome(barbeiro.sobreNome());
        novobarbeiro.setCpf(barbeiro.cpf());
        novobarbeiro.setUsuario(novoUsuarioBarbeiro);
        barbeiroRepository.save(novobarbeiro);
    }

    public BarbeiroResponseDTO converterEmBarbeiroResponseDTO(Barbeiro barbeiro) {
        return new BarbeiroResponseDTO(barbeiro.getNome(), barbeiro.getSobreNome(), barbeiro.getCpf());
    }

    public Barbeiro encontrarBarbeiroPorUsuarioLogado(Long idUsuarioLogado) {
        return barbeiroRepository.findByUsuarioId(idUsuarioLogado)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao("Barbeiro não encontrado", "ERROR: Recurso não encontrado."));
    }

    public Barbeiro buscarPorId(Long idBarbeiro) {
        return barbeiroRepository.findById(idBarbeiro)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao("Barbeiro não encontrado", "ERROR: Recurso não encontrado."));
    }
}
