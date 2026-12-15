package br.com.corteAqui.backend.domains.horario.services;

import br.com.corteAqui.backend.domains.barbeiro.services.BarbeiroService;
import br.com.corteAqui.backend.domains.horario.dto.request.HorarioEdicaoRequestDTO;
import br.com.corteAqui.backend.domains.horario.dto.request.HorarioRequestDTO;
import br.com.corteAqui.backend.domains.horario.dto.response.HorarioResponseDTO;
import br.com.corteAqui.backend.domains.horario.enums.StatusHorario;
import br.com.corteAqui.backend.exceptions.*;
import br.com.corteAqui.backend.domains.barbeiro.model.Barbeiro;
import br.com.corteAqui.backend.domains.horario.model.Horario;
import br.com.corteAqui.backend.domains.agendamento.repository.AgendamentoRepository;
import br.com.corteAqui.backend.domains.horario.repository.HorarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class HorarioService {

    @Autowired
    private HorarioRepository horarioRepository;
    @Autowired
    private AgendamentoRepository agendamentoRepository;
    @Autowired
    private BarbeiroService barbeiroService;

    public void cadastrar(HorarioRequestDTO dados, Long idUsuarioLogado) {
        Barbeiro barbeiroBuscado = barbeiroService.encontrarBarbeiroPorUsuarioLogado(idUsuarioLogado);

        boolean duplicado =
                horarioRepository.existsByBarbeiroIdAndDataHorarioAndHora(
                        barbeiroBuscado.getId(),
                        dados.dataHorario(),
                        dados.hora()
                );

        if (duplicado) {
            throw new ExecaoInformacoesDuplicadas("Já existe um horário cadastrado nesse horário", "ERROR: Informações duplicadas.");
        }

        boolean horaEAntesDaHoraAtual = verificarSeHoraEAntesDaHoraAtual(dados.dataHorario(), dados.hora());

        if(horaEAntesDaHoraAtual) {
            throw new ExcecaoHoraInvalida("A hora não pode ser anterior a atual", "Error: Hora inválida.");
        }

        Horario horario = new Horario();
        horario.setBarbeiro(barbeiroBuscado);
        horario.setDataHorario(dados.dataHorario());
        horario.setHora(dados.hora());
        horario.setStatusHorario(StatusHorario.DISPONIVEL);

        horarioRepository.save(horario);
    }

    public List<HorarioResponseDTO> listarPorBarbeiro(Long idUsuarioLogado) {

        Barbeiro barbeiroBuscado = barbeiroService.encontrarBarbeiroPorUsuarioLogado(idUsuarioLogado);

        if(barbeiroBuscado == null) {
            throw new RecursoNaoEncontradoExcecao("Barbeiro não encontrado", "ERROR: Recurso não encontrado.");
        }

        List<HorarioResponseDTO> todosHorarios =  horarioRepository.findByBarbeiroIdAndStatusHorarioNot(
                        barbeiroBuscado.getId(),
                        StatusHorario.REMOVIDO
                )
                .stream()
                .map(this::converterParaDTO)
                .toList();

        if(todosHorarios.isEmpty()) {
            throw new ExcecaoListaVazia("Não há horários cadastrados", "ERROR: Lista vazia.");
        }

        return todosHorarios;
    }

    public List<HorarioResponseDTO> listarDisponiveis(Long barbeiroId) {

        Barbeiro barbeiro = barbeiroService.buscarPorId(barbeiroId);

        return horarioRepository.buscarDisponiveis(
                    barbeiro.getId(),
                    LocalDate.now(),
                    LocalTime.now().truncatedTo(ChronoUnit.MINUTES),
                    StatusHorario.DISPONIVEL
        )
            .stream()
            .map(this::converterParaDTO)
            .toList();
    }

    public void editar(Long horarioId, Long idUsuarioLogado, HorarioEdicaoRequestDTO dados) {
      
        Barbeiro barbeiroBuscado = barbeiroService.encontrarBarbeiroPorUsuarioLogado(idUsuarioLogado);
      
        Horario horario = buscarPorId(horarioId, barbeiroBuscado.getUsuario().getId());


        LocalDate dataFinal = dados.dataHorario() != null
                ? dados.dataHorario()
                : horario.getDataHorario();

        LocalTime horaFinal = dados.hora() != null
                ? dados.hora()
                : horario.getHora();


        boolean duplicado =
                horarioRepository.existsByBarbeiroIdAndDataHorarioAndHora(
                        barbeiroBuscado.getId(),
                        dataFinal,
                        horaFinal
                );

        if (duplicado) {
            throw new ExecaoInformacoesDuplicadas("Já existe horário para esse barbeiro nessa data e hora.", "ERROR: Informações duplicadas");
        }

        boolean horaEAntesDaHoraAtual = verificarSeHoraEAntesDaHoraAtual(dados.dataHorario(), dados.hora());

        if(horaEAntesDaHoraAtual) {
            throw new ExcecaoHoraInvalida("A hora não pode ser anterior a atual!", "ERROR: Hora inválida.");
        }

        if (agendamentoRepository.existsByHorarioId(horarioId)) {
            throw new ExcecaoStatusAgendamento(
                    "Não é possível editar um horário que já possui agendamento.",
                    "ERROR: Horário com agendamento."
            );
        }

        horario.setDataHorario(dataFinal);
        horario.setHora(horaFinal);

        horarioRepository.save(horario);
    }

    public void excluir(Long horarioId, Long idUsuarioLogado) {
        Horario horario = buscarPorId(horarioId, idUsuarioLogado);

        if (agendamentoRepository.existsByHorarioId(horarioId)) {
            throw new ExcecaoStatusAgendamento(
                    "Não é possível excluir um horário que já possui agendamento.",
                    "ERROR: Horário com agendamento."
            );
        }

        horario.setStatusHorario(StatusHorario.REMOVIDO);
        horarioRepository.save(horario);
    }

    @Transactional
    public void atualizarStatus(Horario horario, StatusHorario statusHorario) {
        horario.setStatusHorario(statusHorario);
        horarioRepository.save(horario);
    }

    private Horario buscarPorId(Long horarioId, Long idUsuarioLogado) {

        Barbeiro barbeiroBuscado = barbeiroService.encontrarBarbeiroPorUsuarioLogado(idUsuarioLogado);

        Horario horarioBuscado = horarioRepository.findByIdAndBarbeiroId(horarioId, barbeiroBuscado.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                "Horário não encontrado para esse barbeiro.", "ERROR: Recurso não encontrado."
        ));

        return horarioBuscado;
    }

    private HorarioResponseDTO converterParaDTO(Horario horario) {

        return new HorarioResponseDTO(
                horario.getId(),
                horario.getDataHorario(),
                horario.getHora(),
                horario.getStatusHorario(),
                horario.getBarbeiro().getId()
        );
    }


    /**
     * @Description: Esse método irá verificar se um hora é anterior a hora atual do dia atual.
     * Exemplo:
     * Data Atual - 2026-02-28
     * Hora Atual - 08:00
     *
     * Data De Entrada: 2026-02-28
     * Hora De Entrada: 07:00
     *
     * O método irá retornar falso. Assim permitindo ser cadastrados horários corretamente.
     * @param dataHora
     * @param hora
     * @return boolean
     */
    private boolean verificarSeHoraEAntesDaHoraAtual(LocalDate dataHora, LocalTime hora) {
      
        if(LocalDate.now().isEqual(dataHora) && hora.isBefore(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))) return true;

        return false;
    }


    public Horario buscarPorId(Long id) {
        return horarioRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoExcecao("Horario não encontrado.", "ERRO: Recurso não encontrado!"));
    }

}
