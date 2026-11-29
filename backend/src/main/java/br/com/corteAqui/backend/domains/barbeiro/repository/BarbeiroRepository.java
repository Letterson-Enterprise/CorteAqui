package br.com.corteAqui.backend.domains.barbeiro.repository;

import br.com.corteAqui.backend.domains.barbeiro.model.Barbeiro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BarbeiroRepository extends JpaRepository<Barbeiro, Long> {
    Optional<Barbeiro> findByUsuarioId(Long id);
}
