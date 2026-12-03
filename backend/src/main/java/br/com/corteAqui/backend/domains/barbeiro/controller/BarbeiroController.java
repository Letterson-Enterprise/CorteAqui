package br.com.corteAqui.backend.domains.barbeiro.controller;

import br.com.corteAqui.backend.domains.barbeiro.dto.request.BarbeiroRequestDTO;
import br.com.corteAqui.backend.domains.barbeiro.services.BarbeiroService;
import br.com.corteAqui.backend.domains.token.services.TokenConfirmacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/barbeiro")
@Tag(name = "Barbeiro", description = "Gerenciador de barbeiros do CorteAqui")
public class BarbeiroController {
    
    @Autowired
    private BarbeiroService barbeiroService;

    @Autowired
    private TokenConfirmacaoService tokenConfirmacaoService;

    @PostMapping
    @Operation(summary = "Cadastrar barbeiro", description = "Cadastra-se um novo barbeiro que não esteja salvo no sistema.")
    @ApiResponse(responseCode = "201")
    public ResponseEntity<String> cadastrarBarbeiro(@RequestBody BarbeiroRequestDTO corpoNovoBarbeiro) {
        barbeiroService.cadastrarBarbeiro(corpoNovoBarbeiro);
        return ResponseEntity.status(HttpStatus.CREATED).body("Usuário Criado com sucesso");
    }

    @PostMapping
    @Operation()
    @ApiResponse(responseCode = "200")
    public ResponseEntity<String> confirmarCliente(@RequestBody BarbeiroRequestDTO corpoNovoBarbeiro) {
        tokenConfirmacaoService.confirmarTokenComBarbeiro();
        return ResponseEntity.status(HttpStatus.OK).body("Token confirmado.");
    }
}
