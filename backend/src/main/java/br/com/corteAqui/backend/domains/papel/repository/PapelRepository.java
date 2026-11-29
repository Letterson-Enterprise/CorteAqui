package br.com.corteAqui.backend.domains.papel.repository;

import br.com.corteAqui.backend.domains.papel.model.Papel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PapelRepository extends JpaRepository<Papel, Long> {
}
