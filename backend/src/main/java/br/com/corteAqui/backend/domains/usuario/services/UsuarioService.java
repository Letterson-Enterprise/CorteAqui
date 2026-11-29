package br.com.corteAqui.backend.domains.usuario.services;

import br.com.corteAqui.backend.exceptions.ExecaoInformacoesDuplicadas;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.domains.papel.model.Papel;
import br.com.corteAqui.backend.domains.email.services.EmailService;
import br.com.corteAqui.backend.domains.papel.services.PapelService;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PapelService papelService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario cadastrarUsuario(String nomeUsuario, String senha, String email, Long idPapel) {
        Usuario novoUsuario = new Usuario();

        novoUsuario.setNomeUsuario(nomeUsuario);
        novoUsuario.setSenha(passwordEncoder.encode(senha));
        Papel papelUsuario = papelService.encontrarPapel(idPapel);
        novoUsuario.setPapel(papelUsuario);
        boolean usuarioExiste = usuarioRepository.existsByNomeUsuario(novoUsuario.getNomeUsuario());
        boolean emailExiste = emailService.verificarEmailExistente(email);

        if (usuarioExiste && emailExiste) {
            throw new ExecaoInformacoesDuplicadas("Já existe um usuário com nome de usuário, email ou senha iguais", "ERROR: Informações duplicadas.");
        }

        novoUsuario = usuarioRepository.save(novoUsuario);

        emailService.cadastrarEmail(email, novoUsuario);

        return novoUsuario;
    }

    @Transactional
    public void atualizarUsuario(Long id, String nomeUsuario) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                        "Usuário não encontrado no sistema.", "ERROR: Recurso não encontrado."));

        if (usuarioRepository.existsByNomeUsuario(nomeUsuario)
                && !usuarioExistente.getNomeUsuario().equals(nomeUsuario)) {
            throw new ExecaoInformacoesDuplicadas(
                    "Já existe um usuário com esse nome de usuário.", "ERROR: Informações duplicadas.");
        }

        usuarioExistente.setNomeUsuario(nomeUsuario);
        usuarioRepository.save(usuarioExistente);
    }
}
