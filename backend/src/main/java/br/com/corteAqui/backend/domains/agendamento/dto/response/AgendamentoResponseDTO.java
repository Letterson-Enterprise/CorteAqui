package br.com.corteAqui.backend.domains.agendamento.dto.response;

import br.com.corteAqui.backend.domains.agendamento.enums.StatusAgendamento;
import br.com.corteAqui.backend.domains.horario.enums.StatusHorario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record AgendamentoResponseDTO(
        Long id,
        LocalDate dataHorario,
        LocalTime hora,
        String nomeServico,
        double preco,
        String nomeCliente,
        StatusAgendamento statusAgendamento,
        StatusHorario statusHorario,
        LocalDateTime dataCriacao,
        LocalDateTime dataConclusao
) {
}
