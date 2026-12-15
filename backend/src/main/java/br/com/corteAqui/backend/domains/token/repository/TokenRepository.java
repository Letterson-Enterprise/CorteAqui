package br.com.corteAqui.backend.domains.token.repository;

import br.com.corteAqui.backend.domains.token.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

    @Query("SELECT t.token FROM Token t WHERE t.usuario.id = ?1 and t.ativo = true")
    Optional<String> encontrarToken(Long idUsuario);

    Optional<Token> findByToken(String token);
}
