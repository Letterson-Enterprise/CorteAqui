package br.com.corteAqui.backend.domains.token.listeners;

import br.com.corteAqui.backend.domains.email.events.EventoEmailCriado;
import br.com.corteAqui.backend.domains.token.services.TokenConfirmacaoService;
import br.com.corteAqui.backend.domains.usuario.events.EventoUsuarioCriado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TokenListener {

    @Autowired
    private TokenConfirmacaoService tokenConfirmacaoService;

    @Async
    @TransactionalEventListener
    public void criarToken(EventoEmailCriado evento) {
        tokenConfirmacaoService.persistirTokenBanco(evento.idUsuario());
        System.out.println("Token Cadastrado com Sucesso!");
    }

}
