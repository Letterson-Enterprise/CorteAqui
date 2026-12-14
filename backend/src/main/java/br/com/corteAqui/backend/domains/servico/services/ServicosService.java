package br.com.corteAqui.backend.domains.servico.services;

import br.com.corteAqui.backend.domains.barbeiro.model.Barbeiro;
import br.com.corteAqui.backend.domains.barbeiro.repository.BarbeiroRepository;
import br.com.corteAqui.backend.domains.barbeiro.services.BarbeiroService;
import br.com.corteAqui.backend.domains.categoria.model.Categoria;
import br.com.corteAqui.backend.domains.categoria.services.CategoriaService;
import br.com.corteAqui.backend.domains.servico.dto.request.ServicoRequestDTO;
import br.com.corteAqui.backend.domains.servico.dto.response.ServicoResponseDTO;
import br.com.corteAqui.backend.domains.servico.model.Servicos;
import br.com.corteAqui.backend.domains.servico.repository.ServicoRepository;
import br.com.corteAqui.backend.exceptions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicosService {

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private BarbeiroService barbeiroService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private BarbeiroRepository barbeiroRepository;

    public void cadastrarServico(ServicoRequestDTO novoServico, Long idUsuarioLogado) {
        boolean servicoExistente = servicoRepository.existsByNomeServico(novoServico.nomeServico());

        if (servicoExistente) {
            throw new ExecaoInformacoesDuplicadas(
                    "Já existe um serviço com o mesmo nome",
                    "ERROR: Informações duplicadas."
            );
        }

        Categoria categoriaBuscada = categoriaService.buscarCategoriaPorId(novoServico.idCategoria());
        Barbeiro barbeiroBuscado = barbeiroService.encontrarBarbeiroPorUsuarioLogado(idUsuarioLogado);

        Servicos servico = new Servicos();
        servico.setNomeServico(novoServico.nomeServico());
        servico.setCategoria(categoriaBuscada);
        servico.setBarbeiro(barbeiroBuscado);
        servico.setPreco(novoServico.preco());

        servicoRepository.save(servico);
    }

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarTodosServicos(Long id) {
        List<ServicoResponseDTO> todosServicos = servicoRepository.listaDeServicosBarbeiro(id)
                .stream()
                .map(this::converterEmServicoResponseDTO)
                .toList();

        System.out.println(todosServicos);
        System.out.println(id);

        if (todosServicos.isEmpty()) {
            throw new ExcecaoListaVazia("Não há serviços cadastrados", "ERROR: Lista vazia.");
        }

        return todosServicos;
    }

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarServicosPorBarbeiro(Long barbeiroId) {
        if (!barbeiroRepository.existsById(barbeiroId)) {
            throw new RecursoNaoEncontradoExcecao(
                    "Barbeiro não encontrado",
                    "ERROR: Recurso não encontrado."
            );
        }

        return servicoRepository.findByBarbeiroIdOrderByNomeServicoAscIdAsc(barbeiroId)
                .stream()
                .map(this::converterEmServicoResponseDTO)
                .toList();
    }

    public ServicoResponseDTO converterEmServicoResponseDTO(Servicos servico) {
        return new ServicoResponseDTO(servico.getId(), servico.getNomeServico(), servico.getPreco());
    }

    public Servicos buscarServicoPorId(Long id, Long idBarbeiro) {
        if (id <= 0) {
            throw new ExececaoNumerosInvalidos(
                    "Números negativos não são permitidos",
                    "ERROR: Números inválidos."
            );
        }

        Servicos servicoBuscado = servicoRepository.encontrarServicoPorIdEBarbeiro(id, idBarbeiro)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                        "Serviço não encontrado",
                        "ERROR: Recurso não encontrado."
                ));

        System.out.println(servicoBuscado);

        return servicoBuscado;
    }

    public ServicoResponseDTO atualizarServico(
            ServicoRequestDTO novosDadosServico, Long id, Long idUsuarioLogado) {
        Servicos servicoBuscado = buscarServicoPorId(id, idUsuarioLogado);

        Servicos servicoExistente = servicoRepository.verificarSeNomeExisteEmOutraLinha(
                novosDadosServico.nomeServico(), servicoBuscado.getId()
        );

        if (servicoExistente != null) {
            throw new ExecaoInformacoesDuplicadas(
                    "Já existe um serviço com o mesmo nome",
                    "ERROR: Informações duplicadas."
            );
        }

        servicoBuscado.setPreco(novosDadosServico.preco());
        servicoBuscado.setNomeServico(novosDadosServico.nomeServico());

        Categoria categoriaBuscada = categoriaService.buscarCategoriaPorId(novosDadosServico.idCategoria());
        Barbeiro barbeiroBuscado = barbeiroService.encontrarBarbeiroPorUsuarioLogado(idUsuarioLogado);

        servicoBuscado.setBarbeiro(barbeiroBuscado);
        servicoBuscado.setCategoria(categoriaBuscada);

        Servicos servicoAtualizado = servicoRepository.save(servicoBuscado);
        return converterEmServicoResponseDTO(servicoAtualizado);
    }

    @Transactional
    public void deletarServico(Long id, Long idUsuarioLogado) {
        Servicos servicoBuscado = buscarServicoPorId(id, idUsuarioLogado);

        if (servicoBuscado == null) {
            throw new RecursoNaoEncontradoExcecao(
                    "Serviço não encontrado",
                    "ERROR: Recurso não encontrado."
            );
        }

        servicoRepository.deletarServicoPorId(id);
    }

    public ServicoResponseDTO visualizarServico(Long id, Long idUsuarioLogado) {
        Servicos servicoBuscado = buscarServicoPorId(id, idUsuarioLogado);
        return converterEmServicoResponseDTO(servicoBuscado);
    }

    public Servicos buscarServicoPorId(Long id) {
        return servicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoExcecao(
                        "Serviço não encontrado",
                        "ERRO: Recurso não encontrado!"
                ));
    }
}