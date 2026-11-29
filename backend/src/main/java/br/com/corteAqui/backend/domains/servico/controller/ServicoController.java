package br.com.corteAqui.backend.domains.servico.controller;

import br.com.corteAqui.backend.domains.servico.dto.request.ServicoRequestDTO;
import br.com.corteAqui.backend.domains.servico.dto.response.ServicoResponseDTO;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.servico.services.ServicosService;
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
@RequestMapping("/servicos")
@Tag(name = "Serviços", description = "Gerenciador de serviços do CorteAqui")
@SecurityRequirement(name = "bearer")
public class ServicoController {

    @Autowired
    private ServicosService servicosService;

    @GetMapping
    public ResponseEntity<List<ServicoResponseDTO>> listarTodos(@AuthenticationPrincipal Usuario usuarioLogado) {
        return ResponseEntity.status(HttpStatus.OK).body(servicosService.listarTodosServicos(usuarioLogado.getId()));
    }

    @PostMapping
    public ResponseEntity<String> cadastrarServico(@RequestBody @Valid ServicoRequestDTO corpoServicoRequisicao, @AuthenticationPrincipal Usuario usuarioAtivo) {
        servicosService.cadastrarServico(corpoServicoRequisicao, usuarioAtivo.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body("Serviço cadastrada com sucesso.");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> visualizarServico(@PathVariable Long id, @AuthenticationPrincipal Usuario usuarioAtivo) {
        ServicoResponseDTO servicoBuscado = servicosService.visualizarServico(id, usuarioAtivo.getId());
        return ResponseEntity.status(HttpStatus.OK).body(servicoBuscado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> atualizarServico(@RequestBody @Valid ServicoRequestDTO novosDadosServico, @PathVariable Long id, @AuthenticationPrincipal Usuario usuarioAtivo) {
        System.out.println(usuarioAtivo.getPapel());
        System.out.println(usuarioAtivo.getId());
        System.out.println(usuarioAtivo.getAuthorities());
        System.out.println(usuarioAtivo.getNomeUsuario());
        ServicoResponseDTO servicoAtualizado = servicosService.atualizarServico(novosDadosServico, id,usuarioAtivo.getId());
        return ResponseEntity.status(HttpStatus.OK).body(servicoAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletarServico(@PathVariable Long id, @AuthenticationPrincipal Usuario usuarioAtivo) {
        servicosService.deletarServico(id,usuarioAtivo.getId());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Serviço deletado com sucesso.");
    }
}
