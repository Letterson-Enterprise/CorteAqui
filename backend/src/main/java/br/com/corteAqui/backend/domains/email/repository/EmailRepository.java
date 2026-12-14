package br.com.corteAqui.backend.domains.email.repository;

import br.com.corteAqui.backend.domains.email.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {
    boolean existsByEmail(String email);

    @Query("SELECT e FROM Email e WHERE e.usuario.id = ?1 and e.statusAtivo = true")
    Optional<Email> encontrarEmailPorUsuario(Long id);
    Optional<Email> findByEmail(String email);
}
