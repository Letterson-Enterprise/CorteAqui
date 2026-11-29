package br.com.corteAqui.backend.domains.agendamento.repository;

import br.com.corteAqui.backend.domains.agendamento.enums.StatusAgendamento;
import br.com.corteAqui.backend.domains.agendamento.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    boolean existsByHorarioId(Long horarioId);

    boolean existsByClienteIdAndStatusAgendamento(Long idCliente, StatusAgendamento statusAgendamento);
}