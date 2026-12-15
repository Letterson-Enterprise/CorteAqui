package br.com.corteAqui.backend.domains.agendamento.services;

import br.com.corteAqui.backend.domains.agendamento.dto.request.AgendamentoRequestDTO;
import br.com.corteAqui.backend.domains.agendamento.dto.response.AgendamentoResponseDTO;
import br.com.corteAqui.backend.domains.agendamento.enums.StatusAgendamento;
import br.com.corteAqui.backend.domains.agendamento.model.Agendamento;
import br.com.corteAqui.backend.domains.agendamento.repository.AgendamentoRepository;
import br.com.corteAqui.backend.domains.cliente.model.Cliente;
import br.com.corteAqui.backend.domains.cliente.services.ClienteService;
import br.com.corteAqui.backend.domains.horario.enums.StatusHorario;
import br.com.corteAqui.backend.domains.horario.model.Horario;
import br.com.corteAqui.backend.domains.horario.services.HorarioService;
import br.com.corteAqui.backend.domains.servico.model.Servicos;
import br.com.corteAqui.backend.domains.servico.services.ServicosService;
import br.com.corteAqui.backend.exceptions.ErroExcecao;
import br.com.corteAqui.backend.exceptions.ExecaoInformacoesDuplicadas;
import br.com.corteAqui.backend.exceptions.ExecaoNaoAutorizado;
import br.com.corteAqui.backend.exceptions.ExcecaoCamposInvalidos;
import br.com.corteAqui.backend.exceptions.ExcecaoStatusAgendamento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private ServicosService servicosService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private HorarioService horarioService;

    @Transactional
    public void realizarAgendamento(AgendamentoRequestDTO corpoAgendamento, Long idUsuarioLogado, Long idHorario) {
        Cliente clienteLogado = clienteService.buscarClientePorUsuarioLogado(idUsuarioLogado);

        Servicos servicoEscolhido = servicosService.buscarServicoPorId(corpoAgendamento.idServico());

        Horario horarioEscolhido = horarioService.buscarPorId(idHorario);

        if (horarioEscolhido.getStatusHorario() != StatusHorario.DISPONIVEL
                || agendamentoRepository.existsByHorarioId(idHorario)) {
            throw new ExcecaoStatusAgendamento(
                    "Horário não está disponível para agendamento.",
                    "ERROR: Horário indisponível."
            );
        }

        if (!Objects.equals(servicoEscolhido.getBarbeiro().getId(), horarioEscolhido.getBarbeiro().getId())) {
            throw new ExcecaoCamposInvalidos(
                    "O serviço selecionado não pertence ao barbeiro do horário.",
                    "ERROR: Serviço inválido."
            );
        }

        if (agendamentoRepository.existsByClienteIdAndStatusAgendamento(clienteLogado.getId(), StatusAgendamento.AGENDADO)) {
            throw new ExecaoInformacoesDuplicadas("Você já possui um agendamento marcado!", "ERRO: Informações duplicadas");
        }

        Agendamento agendamento = new Agendamento();
        agendamento.setCliente(clienteLogado);
        agendamento.setHorario(horarioEscolhido);
        agendamento.setServicos(servicoEscolhido);
        agendamento.setStatusAgendamento(StatusAgendamento.AGENDADO);
        agendamento.setDataCriacao(LocalDateTime.now());

        try {
            agendamentoRepository.save(agendamento);
            horarioService.atualizarStatus(horarioEscolhido, StatusHorario.AGENDADO);
        } catch (Exception e) {
            throw new ErroExcecao("Error interno: " + e.getMessage(), "Erro Interno!");
        }
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponseDTO> listarAgendamentosDoBarbeiro(Long idUsuarioLogado) {
        return agendamentoRepository
                .findByHorarioBarbeiroUsuarioIdOrderByHorarioDataHorarioDescHorarioHoraDesc(idUsuarioLogado)
                .stream()
                .map(this::converterParaResponseDTO)
                .toList();
    }

    @Transactional
    public void concluirAgendamento(Long idAgendamento, Long idUsuarioLogado) {
        Agendamento agendamento = agendamentoRepository
                .findByIdAndHorarioBarbeiroUsuarioId(idAgendamento, idUsuarioLogado)
                .orElseThrow(() -> new ExecaoNaoAutorizado(
                        "Agendamento não encontrado ou não pertence ao barbeiro autenticado.",
                        "ERROR: Acesso negado."
                ));

        if (agendamento.getStatusAgendamento() != StatusAgendamento.AGENDADO) {
            throw new ExcecaoStatusAgendamento(
                    "Somente agendamentos com status AGENDADO podem ser concluídos.",
                    "ERROR: Transição de status inválida."
            );
        }

        agendamento.setStatusAgendamento(StatusAgendamento.CONCLUIDO);
        agendamento.setDataConclusao(LocalDateTime.now());

        try {
            agendamentoRepository.save(agendamento);
            horarioService.atualizarStatus(agendamento.getHorario(), StatusHorario.CONCLUIDO);
        } catch (Exception e) {
            throw new ErroExcecao("Error interno: " + e.getMessage(), "Erro Interno!");
        }
    }

    private AgendamentoResponseDTO converterParaResponseDTO(Agendamento agendamento) {
        return new AgendamentoResponseDTO(
                agendamento.getId(),
                agendamento.getHorario().getDataHorario(),
                agendamento.getHorario().getHora(),
                agendamento.getServicos().getNomeServico(),
                agendamento.getServicos().getPreco(),
                agendamento.getCliente().getNome() + " " + agendamento.getCliente().getSobreNome(),
                agendamento.getStatusAgendamento(),
                agendamento.getHorario().getStatusHorario(),
                agendamento.getDataCriacao(),
                agendamento.getDataConclusao()
        );
    }
}
