package br.com.corteAqui.backend.domains.cliente.controller;

import br.com.corteAqui.backend.domains.cliente.dto.request.ClienteRequestAtualizacaoDTO;
import br.com.corteAqui.backend.domains.cliente.dto.request.ClienteRequestDTO;
import br.com.corteAqui.backend.domains.usuario.dto.request.UsuarioRequestAtualizacaoDTO;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.cliente.services.ClienteService;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
    private UsuarioService usuarioService;

    @PostMapping
    @Operation(summary = "Cadastrar clientes", description = "Cadastra-se um novo cliente que não esteja salvo no sistema.")
    @ApiResponse(responseCode = "201")
    public ResponseEntity<String> cadastrarCliente(@RequestBody @Valid ClienteRequestDTO corpoCliente) {
        clienteService.cadastrarCliente(corpoCliente);

        return ResponseEntity.status(HttpStatus.CREATED).body("Usuário cadastrado com sucesso.");
    }

    @PutMapping("/editar/informacoes/cliente")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Atualizar cliente", description = "Atualiza-se as informações do cliente da sessão atual autenticada.")
    @ApiResponse(responseCode = "200")
    public ResponseEntity<String> atualizarCliente(@AuthenticationPrincipal Usuario usuario, @RequestBody @Valid ClienteRequestAtualizacaoDTO corpoCliente) {
        clienteService.atualizarCliente(usuario.getId(), corpoCliente);
        return ResponseEntity.ok("Cliente atualizado com sucesso.");
    }

    @PutMapping("/editar/informacoes/usuario")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Atualizar usuário", description = "Atualiza-se as informações do usuário da sessão atual autenticada.")
    @ApiResponse(responseCode = "200")
    public ResponseEntity<String> editarInformacoesUsuario(@AuthenticationPrincipal Usuario usuario, @RequestBody @Valid UsuarioRequestAtualizacaoDTO corpoUsuario) {
        usuarioService.atualizarUsuario(usuario.getId(), corpoUsuario.nomeUsuario());
        return ResponseEntity.ok("Usuário atualizado com sucesso.");
    }
    @GetMapping("/barbeiros/{barbeiroId}/horarios-disponiveis")
    public ResponseEntity<List<HorarioResponseDTO>> listarHorariosDisponiveis(
        @PathVariable Long barbeiroId) {

    return ResponseEntity.ok(horarioService.listarDisponiveis(barbeiroId));
    }
}
