package br.com.corteAqui.backend.domains.cliente.services;

import br.com.corteAqui.backend.domains.cliente.dto.request.ClienteRequestAtualizacaoDTO;
import br.com.corteAqui.backend.domains.cliente.dto.request.ClienteRequestDTO;
import br.com.corteAqui.backend.exceptions.ErroExcecao;
import br.com.corteAqui.backend.exceptions.ExcecaoUsuarioInativo;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.domains.cliente.model.Cliente;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ClienteRepository clienteRepository;


    /**
     * @Author: Jefferson Matheus
     * @Description: Esse método é utilizado para cadastrar/consolidar um usuário.
     * Esse método no fluxo servirá para o usuário que for cliente completar suas informações
     * no sistema. O método irá receber dois parâmetros o corpo da requisição e o id do usuário logado no momento.
     * @param cliente
     * @param idUsuarioLogado
     */
    @Transactional
    public void cadastrarCliente(ClienteRequestDTO cliente, Long idUsuarioLogado) {
        Cliente novoCliente = new Cliente();
        Usuario usuarioCliente = usuarioService.buscarUsuarioPorId(idUsuarioLogado);
        novoCliente.setNome(cliente.nome());
        novoCliente.setSobreNome(cliente.sobreNome());
        novoCliente.setUsuario(usuarioCliente);

        if(!usuarioCliente.isAtivo()) {
            throw new ExcecaoUsuarioInativo("Usuário não completou a confirmação", "ERROR: Usuário não está ativo");
        }

        try {
            clienteRepository.save(novoCliente);
        } catch (RuntimeException e) {
            throw new ErroExcecao("Erro durante execução: ", e.getMessage());
        }

    }

    @Transactional
    public void atualizarCliente(Long id, ClienteRequestAtualizacaoDTO cliente) {
        Usuario usuarioCliente = usuarioService.buscarUsuarioPorId(id);

        if(!usuarioCliente.isAtivo()) {
            throw new ExcecaoUsuarioInativo("Usuário " + usuarioCliente.getNomeUsuario() + " Não" +
                    " completou a verificação por e-mail!", "ERROR: Usuário inativo");
        }

        Cliente clienteExistente = buscarClientePorUsuarioLogado(id);

        clienteExistente.setNome(cliente.nome());
        clienteExistente.setSobreNome(cliente.sobreNome());
        try {
            clienteRepository.save(clienteExistente);
        } catch (RuntimeException e) {
            throw new ErroExcecao("Erro durante a execução: ", e.getMessage());
        }

    }

    public Cliente buscarClientePorUsuarioLogado(Long id) {
        return clienteRepository.encontrarClientePeloUsuario(id).orElseThrow(() -> new RecursoNaoEncontradoExcecao("Cliente não encontrado no sistema.", "ERROR: Recurso não encontrado."));
    }
}
