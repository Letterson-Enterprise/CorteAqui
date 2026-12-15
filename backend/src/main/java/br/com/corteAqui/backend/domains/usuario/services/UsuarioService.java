package br.com.corteAqui.backend.domains.usuario.services;

import br.com.corteAqui.backend.domains.barbeiro.dto.request.BarbeiroRequestDTO;
import br.com.corteAqui.backend.domains.usuario.dto.request.UsuarioRequestDTO;
import br.com.corteAqui.backend.domains.usuario.events.EventoUsuarioCriado;
import br.com.corteAqui.backend.domains.usuario.papeisEnum.PapeisUsuario;
import br.com.corteAqui.backend.exceptions.ErroExcecao;
import br.com.corteAqui.backend.exceptions.ExcecaoUsuarioInativo;
import br.com.corteAqui.backend.exceptions.ExecaoInformacoesDuplicadas;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.domains.papel.model.Papel;
import br.com.corteAqui.backend.domains.email.services.EmailService;
import br.com.corteAqui.backend.domains.papel.services.PapelService;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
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

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    /**
     * @Author: Jefferson Matheus
     * @Description: Esse metodo é responsavel por cadastrar um usuario.
     * Esse metodo será usado para o fluxo de cadastro de um usuario cliente por padrão.
     * Ao final do cadastro, será emitido uma mensagem para ser cadastrado o E-mail.
     * @param usuario
     */
    @Transactional
    public void registrarUsuario(UsuarioRequestDTO usuario) {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNomeUsuario(usuario.nomeUsuario());
        novoUsuario.setSenha(passwordEncoder.encode(usuario.senha()));
        Papel papelUsuario = papelService.encontrarPapel(PapeisUsuario.CLIENTE.getValor());
        novoUsuario.setPapel(papelUsuario);
        novoUsuario.setAtivo(false);
        boolean usuarioExiste = usuarioRepository.existsByNomeUsuario(novoUsuario.getNomeUsuario());
        boolean emailExiste = emailService.verificarEmailExistente(usuario.email());

        if (usuarioExiste || emailExiste) {
            throw new ExecaoInformacoesDuplicadas(
                    "Já existe um usuário com este nome de usuário ou email!",
                    "ERROR: Informações duplicadas."
            );
        }

        try {
            Usuario usuarioCriado =  usuarioRepository.save(novoUsuario);
            applicationEventPublisher.publishEvent(new EventoUsuarioCriado(
                    usuarioCriado,
                    usuario.email(),
                    "Usuário Cadastrado Com Sucesso!"
            ));
        } catch (RuntimeException e){
            throw new ErroExcecao("Erro Durante a execução: ", e.getMessage());
        }
    }


    @Transactional
    public Usuario registrarUsuarioDoSeed(UsuarioRequestDTO usuario) {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNomeUsuario(usuario.nomeUsuario());
        novoUsuario.setSenha(passwordEncoder.encode(usuario.senha()));
        Papel papelUsuario = papelService.encontrarPapel(PapeisUsuario.CLIENTE.getValor());
        novoUsuario.setPapel(papelUsuario);
        novoUsuario.setAtivo(false);
        boolean usuarioExiste = usuarioRepository.existsByNomeUsuario(novoUsuario.getNomeUsuario());
        boolean emailExiste = emailService.verificarEmailExistente(usuario.email());

        if (usuarioExiste || emailExiste) {
            throw new ExecaoInformacoesDuplicadas(
                    "Já existe um usuário com este nome de usuário ou email!",
                    "ERROR: Informações duplicadas."
            );
        }

        try {
            return usuarioRepository.save(novoUsuario);
        } catch (RuntimeException e) {
            throw new ErroExcecao("Erro Durante a execução: ", e.getMessage());
        }
    }

    /**
     * @Author: Jefferson Matheus
     * @Description: Esse metodo é responsavel por cadastrar um usuario.
     * Esse metodo será usado para o fluxo de cadastro de um usuario barbeiro por padrão.
     * @param usuario
     */
    @Transactional
    public Usuario registrarUsuario(BarbeiroRequestDTO usuario) {
        Usuario novoUsuario = new Usuario();
        Usuario usuarioCriado = null;
        novoUsuario.setNomeUsuario(usuario.nomeUsuario());
        novoUsuario.setSenha(passwordEncoder.encode(usuario.senha()));
        Papel papelUsuario = papelService.encontrarPapel(PapeisUsuario.BARBEIRO.getValor());
        novoUsuario.setPapel(papelUsuario);
        novoUsuario.setAtivo(true);
        boolean usuarioExiste = usuarioRepository.existsByNomeUsuario(novoUsuario.getNomeUsuario());
        boolean emailExiste = emailService.verificarEmailExistente(usuario.email());

        if (usuarioExiste || emailExiste) {
            throw new ExecaoInformacoesDuplicadas(
                    "Já existe um usuário com este nome de usuário ou email",
                    "ERROR: Informações duplicadas."
            );
        }

        try {
            usuarioCriado = usuarioRepository.save(novoUsuario);
        } catch (RuntimeException e){
            throw new ErroExcecao("Erro Durante a execução: ", e.getMessage());
        }

        return usuarioCriado;
    }

    /**
     * @Autor: Letícia Geovana
     * @Description: Método para ativar conta do usuário cliente.
     * @Params: idUsuario
     * @Return: void
     **/
    @Transactional
    public void ativarConta(Long idUsuario) {
        Usuario usuario = buscarUsuarioPorId(idUsuario);
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void atualizarUsuario(Long id, String nomeUsuario) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                        "Usuário não encontrado no sistema.",
                        "ERROR: Recurso não encontrado."
                ));


        if(!usuarioExistente.isAtivo()) {
            throw new ExcecaoUsuarioInativo("Usuário " + usuarioExistente.getNomeUsuario() + " Não " +
                    "completou a verificação por e-mail!", "ERROR: Usuário inativo");
        }

        if (usuarioRepository.existsByNomeUsuario(nomeUsuario)
                && !usuarioExistente.getNomeUsuario().equals(nomeUsuario)) {
            throw new ExecaoInformacoesDuplicadas(
                    "Já existe um usuário com esse nome de usuário.", "ERROR: Informações duplicadas.");
        }

        usuarioExistente.setNomeUsuario(nomeUsuario);

        try {
            usuarioRepository.save(usuarioExistente);
        } catch (RuntimeException e) {
            throw new ErroExcecao("Erro Durante a execução: ", e.getMessage());
        }

    }

    public Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                "Usuário não encontrado no sistema.", "ERROR: Recurso não encontrado."
        ));
    }
}
