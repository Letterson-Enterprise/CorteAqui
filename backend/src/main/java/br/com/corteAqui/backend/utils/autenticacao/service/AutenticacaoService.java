package br.com.corteAqui.backend.utils.autenticacao.service;

import br.com.corteAqui.backend.exceptions.ExcecaoCamposInvalidos;
import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usuarioRepository.findByNomeUsuario(username).orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
    }

    public void verificarCamposValidos(String nomeUsuario, String senha) {
        if(nomeUsuario.isBlank() || senha.isBlank()) {
            throw new ExcecaoCamposInvalidos("Todos os campos devem ser preenchidos", "ERROR: Campos inválidos.");
        }
    }
}
