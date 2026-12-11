package br.com.corteAqui.backend.domains.horario.dto.response;

import br.com.corteAqui.backend.domains.horario.enums.StatusHorario;

import java.time.LocalDate;
import java.time.LocalTime;

public record HorarioResponseDTO(
        Long id,
        LocalDate dataHorario,
        LocalTime hora,
        StatusHorario statusHorario,
        Long barbeiroId
) {
}