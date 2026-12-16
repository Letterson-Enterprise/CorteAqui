package br.com.corteAqui.backend.domains.token.services;

import br.com.corteAqui.backend.domains.papel.model.Papel;
import br.com.corteAqui.backend.domains.token.model.Token;
import br.com.corteAqui.backend.domains.token.repository.TokenRepository;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.papeisEnum.PapeisUsuario;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;
import br.com.corteAqui.backend.exceptions.ExcecaoTokenInativo;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenConfirmacaoServiceTest {

    @Mock
    private TokenRepository tokenRepository;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private TokenConfirmacaoService tokenConfirmacaoService;

    @Test
    void deveConfirmarContaDoClienteEInvalidarToken() {
        Token token = criarToken("ABC123", PapeisUsuario.CLIENTE, false, true);
        when(tokenRepository.findByToken("ABC123")).thenReturn(Optional.of(token));

        String mensagem = tokenConfirmacaoService.confirmarContaCliente(" abc123 ");

        assertThat(mensagem).isEqualTo("Conta confirmada com sucesso.");
        assertThat(token.isAtivo()).isFalse();
        verify(usuarioService).ativarConta(1L);
        verify(tokenRepository).save(token);
    }

    @Test
    void deveRejeitarTokenNaoEncontrado() {
        when(tokenRepository.findByToken("ABC123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tokenConfirmacaoService.confirmarContaCliente("abc123"))
                .isInstanceOf(RecursoNaoEncontradoExcecao.class)
                .satisfies(excecao -> assertThat(((RecursoNaoEncontradoExcecao) excecao).getMensagem())
                        .isEqualTo("Token inválido ou não encontrado."));

        verify(usuarioService, never()).ativarConta(1L);
        verify(tokenRepository, never()).save(any(Token.class));
    }

    @Test
    void deveRejeitarTokenJaUtilizado() {
        Token token = criarToken("ABC123", PapeisUsuario.CLIENTE, false, false);
        when(tokenRepository.findByToken("ABC123")).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> tokenConfirmacaoService.confirmarContaCliente("ABC123"))
                .isInstanceOf(ExcecaoTokenInativo.class)
                .satisfies(excecao -> assertThat(((ExcecaoTokenInativo) excecao).getMensagem())
                        .isEqualTo("Este token já foi utilizado."));

        verify(usuarioService, never()).ativarConta(1L);
    }

    @Test
    void deveRejeitarContaJaConfirmada() {
        Token token = criarToken("ABC123", PapeisUsuario.CLIENTE, true, true);
        when(tokenRepository.findByToken("ABC123")).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> tokenConfirmacaoService.confirmarContaCliente("ABC123"))
                .isInstanceOf(ExcecaoTokenInativo.class)
                .satisfies(excecao -> assertThat(((ExcecaoTokenInativo) excecao).getMensagem())
                        .isEqualTo("A conta já foi confirmada anteriormente."));

        verify(usuarioService, never()).ativarConta(1L);
    }

    @Test
    void deveRejeitarTokenDeUsuarioQueNaoSejaCliente() {
        Token token = criarToken("ABC123", PapeisUsuario.BARBEIRO, false, true);
        when(tokenRepository.findByToken("ABC123")).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> tokenConfirmacaoService.confirmarContaCliente("ABC123"))
                .isInstanceOf(RecursoNaoEncontradoExcecao.class)
                .satisfies(excecao -> assertThat(((RecursoNaoEncontradoExcecao) excecao).getMensagem())
                        .isEqualTo("Token inválido para confirmação de conta."));

        verify(usuarioService, never()).ativarConta(1L);
        verify(tokenRepository, never()).save(token);
    }

    private Token criarToken(String codigo, PapeisUsuario papelUsuario, boolean contaAtiva, boolean tokenAtivo) {
        Papel papel = new Papel();
        papel.setDescricaoPapel(papelUsuario.name());

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNomeUsuario("cliente.teste");
        usuario.setSenha("senha-codificada");
        usuario.setPapel(papel);
        usuario.setAtivo(contaAtiva);

        Token token = new Token();
        token.setToken(codigo);
        token.setUsuario(usuario);
        token.setAtivo(tokenAtivo);

        return token;
    }
}
