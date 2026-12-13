package br.com.corteAqui.backend.domains.email.repository;

import br.com.corteAqui.backend.domains.email.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {
    boolean existsByEmail(String email);
    Optional<Email> findByEmail(String email);
}
