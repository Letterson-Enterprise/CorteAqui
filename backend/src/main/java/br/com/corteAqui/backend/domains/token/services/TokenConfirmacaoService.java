package br.com.corteAqui.backend.domains.token.services;

import br.com.corteAqui.backend.domains.token.events.EventoTokenCriado;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;
import br.com.corteAqui.backend.exceptions.ErroExcecao;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.domains.cliente.model.Cliente;
import br.com.corteAqui.backend.domains.token.model.Token;
import br.com.corteAqui.backend.domains.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.domains.token.repository.TokenRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TokenConfirmacaoService {

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    /**
     * Método usado para gerar uma string aleatória de 6 dígitos.
     * É usado o método nextAlphanumeric da classe RandomStringUtils
     * da biblioteca Apache.commons.lang3.
     * Exemplo: fjipOW
     * @Autor: Jefferson Matheus
     * @return String
     */
    public String gerarTokenConfirmacao() {
        return RandomStringUtils.secure().nextAlphanumeric(6).toUpperCase();
    }


    /**
     * Metodo utilizado para persistir o token de confirmação
     * gerado para o base de dados.
     * @Autor: Jefferson Matheus
     * @Params: usuarioId, id do usuário que será usado gravar na base de dados.
     * @Return: void
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void persistirTokenBanco(Long usuarioId) throws ErroExcecao {
        String tokenConfirmacao = gerarTokenConfirmacao();

        try {
            Token token = new Token();
            token.setToken(tokenConfirmacao);
            token.setUsuario(usuarioService.buscarUsarioPorId(usuarioId));
            token.setAtivo(true);
            Token tokenCriado = tokenRepository.save(token);
            applicationEventPublisher.publishEvent(new EventoTokenCriado("Token Criado", tokenCriado.getUsuario().getId(), tokenCriado.getToken()));
        } catch (Exception e) {
            throw new ErroExcecao("Erro interno do servidor ao persistir o token: " + e.getMessage(), "ERROR: Erro interno do servidor.");
        }
    }


    public String recuperarToken(Long idUsuario) {
        return tokenRepository.encontrarToken(idUsuario).orElseThrow(() -> new RecursoNaoEncontradoExcecao("ERRO: Token não encontrado", "ERRO: Recurson não encontrado"));
    }
}
