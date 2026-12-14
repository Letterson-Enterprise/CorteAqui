package br.com.corteAqui.backend.domains.email.listeners;

import br.com.corteAqui.backend.domains.email.model.Email;
import br.com.corteAqui.backend.domains.email.services.EmailService;
import br.com.corteAqui.backend.domains.token.events.EventoTokenCriado;
import br.com.corteAqui.backend.domains.token.model.Token;
import br.com.corteAqui.backend.domains.token.services.TokenConfirmacaoService;
import br.com.corteAqui.backend.domains.usuario.events.EventoUsuarioCriado;
import br.com.corteAqui.backend.utils.email.EnviadorEmailService;
import br.com.corteAqui.backend.utils.leitor.Leitor;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.token.TokenService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.io.IOException;

@Component
public class EmailEscutador {

    @Autowired
    private EmailService emailService;

    @Autowired
    private EnviadorEmailService enviadorEmailService;


    @Async
    @TransactionalEventListener
    public void cadastrarEmail(EventoUsuarioCriado evento) {
        emailService.cadastrarEmail(evento.emailUsuarioCriado(), evento.usuarioCriado());
        System.out.println(evento.mensagem() + " - " + "Email Cadastrado");
    }

    @Async
    @TransactionalEventListener
    public void enviarEmail(EventoTokenCriado evento) throws MessagingException, IOException {
        Email email = emailService.encontrarEmailPorUsuario(evento.idUsuario());
        String assunto = "E-mail de verificação";
        enviadorEmailService.enviarEmailComTampleteHtml(email.getEmail(), assunto, evento.tokenConfirmacao());
        System.out.println("E-mail Enviado com sucesso!");
    }
}
