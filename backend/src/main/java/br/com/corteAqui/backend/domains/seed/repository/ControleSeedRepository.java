package br.com.corteAqui.backend.domains.seed.repository;

import br.com.corteAqui.backend.domains.seed.model.ControleSeed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ControleSeedRepository extends JpaRepository<ControleSeed, Long> {
}
