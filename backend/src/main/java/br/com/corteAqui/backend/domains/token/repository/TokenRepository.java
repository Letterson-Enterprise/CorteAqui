package br.com.corteAqui.backend.domains.token.repository;

import br.com.corteAqui.backend.domains.token.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
}
