package br.com.corteAqui.backend.domains.agendamento.controller;

import br.com.corteAqui.backend.domains.agendamento.dto.request.AgendamentoRequestDTO;
import br.com.corteAqui.backend.domains.agendamento.dto.response.AgendamentoResponseDTO;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.agendamento.services.AgendamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Agendamentos", description = "Controlador responsável por receber requisições para agendamentos.")
@SecurityRequirement(name = "bearer")
@RequestMapping("/agendamentos")
public class AgendamentoController {

    @Autowired
    private AgendamentoService agendamentoService;

    @PostMapping("/{idHorario}")
    @Operation(summary = "Criar Agendamento", description = "Criar o agendamento com base no horário escolhido junto com serviço")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Agendamento criado e marcado com sucesso!"),
            @ApiResponse(responseCode = "403", description = "Requisição não autorizada."),
            @ApiResponse(responseCode = "500", description = "Erro Interno do servidor!"),
            @ApiResponse(responseCode = "400", description = "Requisições invalidas!")
    })
    public ResponseEntity<String> fazerAgendamento(@PathVariable Long idHorario, @AuthenticationPrincipal Usuario usuario, @Valid @RequestBody AgendamentoRequestDTO corpoRequisicao) {
        agendamentoService.realizarAgendamento(corpoRequisicao, usuario.getId(), idHorario);
        return ResponseEntity.status(HttpStatus.CREATED).body("Agendamento marcado com sucesso!");
    }

    @GetMapping("/barbeiro")
    @Operation(summary = "Listar agendamentos do barbeiro", description = "Lista os agendamentos vinculados aos horários do barbeiro autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Agendamentos listados com sucesso."),
            @ApiResponse(responseCode = "403", description = "Requisição não autorizada.")
    })
    public ResponseEntity<List<AgendamentoResponseDTO>> listarAgendamentosDoBarbeiro(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(agendamentoService.listarAgendamentosDoBarbeiro(usuario.getId()));
    }

    @PatchMapping("/{idAgendamento}/concluir")
    @Operation(summary = "Concluir agendamento", description = "Conclui um agendamento AGENDADO pertencente ao barbeiro autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Agendamento concluído com sucesso."),
            @ApiResponse(responseCode = "403", description = "Agendamento não pertence ao barbeiro autenticado."),
            @ApiResponse(responseCode = "409", description = "Agendamento já concluído.")
    })
    public ResponseEntity<String> concluirAgendamento(@PathVariable Long idAgendamento, @AuthenticationPrincipal Usuario usuario) {
        agendamentoService.concluirAgendamento(idAgendamento, usuario.getId());
        return ResponseEntity.ok("Agendamento concluído com sucesso!");
    }
}
