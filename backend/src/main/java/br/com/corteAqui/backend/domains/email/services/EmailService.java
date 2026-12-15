package br.com.corteAqui.backend.domains.email.services;

import br.com.corteAqui.backend.domains.email.events.EventoEmailCriado;
import br.com.corteAqui.backend.domains.email.model.Email;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.email.repository.EmailRepository;
import br.com.corteAqui.backend.exceptions.ErroExcecao;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailService {
    @Autowired
    private EmailRepository emailRepository;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void cadastrarEmail(String email, Usuario usuario) {
        try {
            Email emailCriado = salvarEmail(email, usuario);
            applicationEventPublisher.publishEvent(new EventoEmailCriado("Email Criado Com Sucesso!", emailCriado.getUsuario().getId()));
        } catch (Exception e) {
            throw new ErroExcecao("Erro Interno Servidor: ", e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void cadastrarEmailDoSeed(String email, Usuario usuario) {
        salvarEmail(email, usuario);
    }

    private Email salvarEmail(String email, Usuario usuario) {
        Email novoEmail = new Email();

        novoEmail.setEmail(email);
        novoEmail.setStatusAtivo(true);
        novoEmail.setUsuario(usuario);

        return emailRepository.save(novoEmail);
    }

    public boolean verificarEmailExistente(String email) {
        return emailRepository.existsByEmail(email);
    }

    public Email encontrarEmailPorUsuario(Long idUsuario) {
        return emailRepository.encontrarEmailPorUsuario(idUsuario).orElseThrow(() -> new RecursoNaoEncontradoExcecao("ERRO: Usuário não encontrado", "ERRO: Recurso não encontrado"));
    }
}
