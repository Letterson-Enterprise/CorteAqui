package br.com.corteAqui.backend.domains.usuario.controller;

import br.com.corteAqui.backend.domains.usuario.dto.request.UsuarioRequestAtualizacaoDTO;
import br.com.corteAqui.backend.domains.usuario.dto.request.UsuarioRequestDTO;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.papeisEnum.PapeisUsuario;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;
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

@RestController
@RequestMapping("api-corteAqui/v1/usuarios")
@Tag(name = "Usuarios", description = "Controllador responsavel por gerenciar usuários.")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Operation(summary = "Registrar Usuários Clientes", description = "Realiza-se o registro de um novo usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Operação Realizada Com Sucesso! Usuário Cliente registrado."),
            @ApiResponse(responseCode = "400", description = "Operação Com Requisição Ruim."),
            @ApiResponse(responseCode = "500", description = "Erro Interno no Servidor.")
    })
    @PostMapping
    public ResponseEntity<String> registrarUsuarioCliente(@RequestBody @Valid UsuarioRequestDTO corpoRequisicao) {
        usuarioService.registrarUsuario(corpoRequisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body("Usuário Criado com sucesso!");
    }

    @PutMapping
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Atualizar usuário", description = "Atualiza-se as informações do usuário da sessão atual autenticada.")
    @ApiResponse(responseCode = "200")
    public ResponseEntity<String> editarInformacoesUsuario(@AuthenticationPrincipal Usuario usuario, @RequestBody @Valid UsuarioRequestAtualizacaoDTO corpoUsuario) {
        usuarioService.atualizarUsuario(usuario.getId(), corpoUsuario.nomeUsuario());
        return ResponseEntity.ok("Usuário atualizado com sucesso.");
    }
}
