package br.com.corteAqui.backend.domains.cliente.controller;

import br.com.corteAqui.backend.domains.cliente.dto.request.ClienteRequestAtualizacaoDTO;
import br.com.corteAqui.backend.domains.cliente.dto.request.ClienteRequestDTO;
import br.com.corteAqui.backend.domains.cliente.dto.request.ConfirmacaoTokenRequestDTO;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.cliente.services.ClienteService;
import br.com.corteAqui.backend.domains.token.services.TokenConfirmacaoService;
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
import br.com.corteAqui.backend.domains.horario.dto.response.HorarioResponseDTO;
import br.com.corteAqui.backend.domains.horario.services.HorarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import br.com.corteAqui.backend.domains.servico.dto.response.ServicoResponseDTO;
import br.com.corteAqui.backend.domains.servico.services.ServicosService;

import java.util.List;


@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Gerenciador de clientes do CorteAqui")
public class ClienteController {

    @Autowired
    private HorarioService horarioService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private ServicosService servicosService;

    @Autowired
    private TokenConfirmacaoService tokenConfirmacaoService;

    @PostMapping
    @Operation(summary = "Cadastrar clientes", description = "Cadastra-se um novo cliente que não esteja salvo no sistema.")
    @ApiResponse(responseCode = "201")
    public ResponseEntity<String> cadastrarCliente(
            @RequestBody @Valid ClienteRequestDTO corpoCliente,
            @AuthenticationPrincipal Usuario usuarioLogado
    ) {
        clienteService.cadastrarCliente(corpoCliente, usuarioLogado.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body("Cliente cadastrado com sucesso.");
    }

    @PostMapping("/confirmacao")
    @Operation(
            summary = "Confirmar conta do cliente",
            description = "Confirma a conta do cliente por meio do token enviado ao e-mail cadastrado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conta confirmada com sucesso."),
            @ApiResponse(responseCode = "400", description = "Token inválido ou não encontrado."),
            @ApiResponse(responseCode = "409", description = "Token já utilizado ou conta já confirmada.")
    })
    public ResponseEntity<String> confirmarContaCliente(@RequestBody @Valid ConfirmacaoTokenRequestDTO corpoRequisicao) {
        String mensagem = tokenConfirmacaoService.confirmarContaCliente(corpoRequisicao.token());
        return ResponseEntity.ok(mensagem);
    }

    @PutMapping("/editar/informacoes/cliente")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Atualizar cliente", description = "Atualiza-se as informações do cliente da sessão atual autenticada.")
    @ApiResponse(responseCode = "200")
    public ResponseEntity<String> atualizarCliente(@AuthenticationPrincipal Usuario usuario, @RequestBody @Valid ClienteRequestAtualizacaoDTO corpoCliente) {
        clienteService.atualizarCliente(usuario.getId(), corpoCliente);
        return ResponseEntity.ok("Cliente atualizado com sucesso.");
    }

    @GetMapping("/barbeiros/{barbeiroId}/horarios-disponiveis")
    public ResponseEntity<List<HorarioResponseDTO>> listarHorariosDisponiveis(@PathVariable Long barbeiroId) {
        return ResponseEntity.ok(horarioService.listarDisponiveis(barbeiroId));
    }

    @GetMapping("/barbeiros/{barbeiroId}/servicos")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Listar serviços oferecidos por um barbeiro")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"),
            @ApiResponse(responseCode = "404", description = "Barbeiro não encontrado")
    })
    public ResponseEntity<List<ServicoResponseDTO>> listarServicosDoBarbeiro(@PathVariable Long barbeiroId) {
        return ResponseEntity.ok(servicosService.listarServicosPorBarbeiro(barbeiroId));
    }
}
