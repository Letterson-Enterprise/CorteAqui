package br.com.corteAqui.backend.cliente.services;

import br.com.corteAqui.backend.cliente.dto.request.ClienteRequestAtualizacaoDTO;
import br.com.corteAqui.backend.cliente.dto.request.ClienteRequestDTO;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.cliente.model.Cliente;
import br.com.corteAqui.backend.usuario.model.Usuario;
import br.com.corteAqui.backend.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.usuario.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ClienteRepository clienteRepository;


    public void cadastrarCliente(ClienteRequestDTO cliente) {
        Usuario novoUsuarioCliente = usuarioService.cadastrarUsuario(cliente.nomeUsuario(), cliente.senha(), cliente.email(), Long.valueOf(1));

        Cliente novoCliente = new Cliente();
        novoCliente.setNome(cliente.nome());
        novoCliente.setSobreNome(cliente.sobreNome());
        novoCliente.setUsuario(novoUsuarioCliente);
        clienteRepository.save(novoCliente);
    }

    @Transactional
    public void atualizarCliente(Long id, ClienteRequestAtualizacaoDTO cliente) {
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao("Cliente não encontrado no sistema.", "ERROR: Recurso não encontrado."));

        clienteExistente.setNome(cliente.nome());
        clienteExistente.setSobreNome(cliente.sobreNome());

        clienteRepository.save(clienteExistente);
    }

    public Cliente buscarClientePorUsuarioLogado(Long id) {
        return clienteRepository.encontrarClientePeloUsuario(id).orElseThrow(() -> new RecursoNaoEncontradoExcecao("Cliente não encontrado no sistema.", "ERROR: Recurso não encontrado."));
    }
}
