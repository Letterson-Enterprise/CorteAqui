package br.com.corteAqui.backend.domains.token.services;

import br.com.corteAqui.backend.domains.token.events.EventoTokenCriado;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.papeisEnum.PapeisUsuario;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;
import br.com.corteAqui.backend.exceptions.ErroExcecao;
import br.com.corteAqui.backend.exceptions.ExcecaoTokenInativo;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.domains.token.model.Token;
import br.com.corteAqui.backend.domains.token.repository.TokenRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.jspecify.annotations.NonNull;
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
     * @Autor: Jefferson Matheus
     * @Description: Método usado para gerar uma string aleatória de 6 dígitos.
     * É usado o método nextAlphanumeric da classe RandomStringUtils
     * da biblioteca Apache.commons.lang3.
     * Exemplo: fjipOW
     * @return String
     */
    public String gerarTokenConfirmacao() {
        return RandomStringUtils.secure().nextAlphanumeric(6).toUpperCase();
    }


    /**
     * @Autor: Jefferson Matheus
     * @Description: Método utilizado para persistir o token de confirmação gerado para o base de dados.
     * @Params: usuarioId, id do usuário que será usado gravar na base de dados.
     * @Return: void
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void persistirTokenBanco(Long usuarioId) throws ErroExcecao {
        String tokenConfirmacao = gerarTokenConfirmacao();

        try {
            Token token = new Token();
            token.setToken(tokenConfirmacao);
            token.setUsuario(usuarioService.buscarUsuarioPorId(usuarioId));
            token.setAtivo(true);
            Token tokenCriado = tokenRepository.save(token);
            applicationEventPublisher.publishEvent(new EventoTokenCriado(
                    "Token Criado", tokenCriado.getUsuario().getId(), tokenCriado.getToken()
                )
            );
        } catch (Exception e) {
            throw new ErroExcecao(
                    "Erro interno do servidor ao persistir o token: " + e.getMessage(),
                    "ERROR: Erro interno do servidor."
            );
        }
    }

    public String recuperarToken(Long idUsuario) {
        return tokenRepository.encontrarToken(idUsuario).orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                "ERRO: Token inválido ou não encontrado",
                "ERRO: Recurso não encontrado"
                )
        );
    }

    /**
     * @Autor: Letícia Geovana
     * @Description: Método utilizado para confirmar a conta do cliente por meio do token enviado ao e-mail cadastrado.
     * @Params: token, código de confirmação informado pelo cliente.
     * @Return: String
     **/
    @Transactional
    public String confirmarContaCliente(String token) {
        String tokenNormalizado = token.trim().toUpperCase();

        Token tokenEncontrado = tokenRepository.findByToken(tokenNormalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                        "Token inválido ou não encontrado.",
                        "ERROR: Recurso não encontrado."
                ));

        if (!tokenEncontrado.isAtivo()) {
            throw new ExcecaoTokenInativo(
                    "Este token já foi utilizado.",
                    "ERROR: Token já utilizado."
            );
        }

        Usuario usuario = getUsuario(tokenEncontrado);

        usuarioService.ativarConta(usuario.getId());
        tokenEncontrado.setAtivo(false);
        tokenRepository.save(tokenEncontrado);

        return "Conta confirmada com sucesso.";
    }

    /**
     * @Autor: Letícia Geovana
     * @Description: Método utilizado para encontrar o cliente por meio do token encontrado.
     * @Params: tokenEncontrado, código de confirmação informado pelo cliente.
     * @Return: Usuario
     **/
    private static @NonNull Usuario getUsuario(Token tokenEncontrado) {
        Usuario usuario = tokenEncontrado.getUsuario();

        if (usuario.isAtivo()) {
            throw new ExcecaoTokenInativo(
                    "A conta já foi confirmada anteriormente.",
                    "ERROR: Token já utilizado."
            );
        }

        if (!PapeisUsuario.CLIENTE.name().equals(usuario.getPapel().getAuthority())) {
            throw new RecursoNaoEncontradoExcecao(
                    "Token inválido para confirmação de conta.",
                    "ERROR: Recurso não encontrado."
            );
        }
        return usuario;
    }
}
