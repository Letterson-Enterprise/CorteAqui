package br.com.corteAqui.backend.domains.usuario.repository;

import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<UserDetails> findByNomeUsuario(String nomeUsuario);
    boolean existsByNomeUsuario(String nome);
}
