package br.com.corteAqui.backend.domains.seed.service;

import br.com.corteAqui.backend.domains.barbeiro.dto.request.BarbeiroRequestDTO;
import br.com.corteAqui.backend.domains.barbeiro.model.Barbeiro;
import br.com.corteAqui.backend.domains.barbeiro.repository.BarbeiroRepository;
import br.com.corteAqui.backend.domains.barbeiro.services.BarbeiroService;
import br.com.corteAqui.backend.domains.categoria.repository.CategoriaRepository;
import br.com.corteAqui.backend.domains.cliente.dto.request.ClienteRequestDTO;
import br.com.corteAqui.backend.domains.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.domains.cliente.services.ClienteService;
import br.com.corteAqui.backend.domains.email.repository.EmailRepository;
import br.com.corteAqui.backend.domains.email.services.EmailService;
import br.com.corteAqui.backend.domains.horario.dto.request.HorarioRequestDTO;
import br.com.corteAqui.backend.domains.horario.repository.HorarioRepository;
import br.com.corteAqui.backend.domains.horario.services.HorarioService;
import br.com.corteAqui.backend.domains.papel.model.Papel;
import br.com.corteAqui.backend.domains.papel.services.PapelService;
import br.com.corteAqui.backend.domains.seed.model.ControleSeed;
import br.com.corteAqui.backend.domains.seed.repository.ControleSeedRepository;
import br.com.corteAqui.backend.domains.servico.dto.request.ServicoRequestDTO;
import br.com.corteAqui.backend.domains.servico.repository.ServicoRepository;
import br.com.corteAqui.backend.domains.servico.services.ServicosService;
import br.com.corteAqui.backend.domains.usuario.dto.request.UsuarioRequestDTO;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.papeisEnum.PapeisUsuario;
import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import br.com.corteAqui.backend.domains.usuario.services.UsuarioService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class SeedDadosIniciaisService {

    private static final Logger log =
            LoggerFactory.getLogger(SeedDadosIniciaisService.class);

    @Autowired private UsuarioService usuarioService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PapelService papelService;
    @Autowired private EmailService emailService;
    @Autowired private EmailRepository emailRepository;
    @Autowired private BarbeiroService barbeiroService;
    @Autowired private BarbeiroRepository barbeiroRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private ServicosService servicosService;
    @Autowired private ServicoRepository servicoRepository;
    @Autowired private HorarioService horarioService;
    @Autowired private HorarioRepository horarioRepository;
    @Autowired private ControleSeedRepository controleSeedRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ClienteService clienteService;
    @Autowired private ClienteRepository clienteRepository;

    @Value("${seed.cliente.senha:}")
    private String senhaCliente;

    @Value("${seed.admin.senha:}")
    private String senhaAdmin;

    @Value("${seed.barbeiro01.senha:}")
    private String senhaBarbeiro01;

    @Value("${seed.barbeiro02.senha:}")
    private String senhaBarbeiro02;

    @Transactional
    public void executar(Clock clock) {

        if (senhaCliente.isBlank()
                || senhaAdmin.isBlank()
                || senhaBarbeiro01.isBlank()
                || senhaBarbeiro02.isBlank()) {

            throw new IllegalStateException(
                    "Credenciais de seed nao configuradas.");
        }

        log.info("Iniciando seed de dados iniciais.");

        criarCliente();
        criarAdmin();

        Barbeiro pedro = criarBarbeiro(
                "Pedro",
                "Almeida",
                "52998224725",
                "barbeiro01.seed",
                "pedro.seed@teste.com",
                senhaBarbeiro01
        );

        Barbeiro lucas = criarBarbeiro(
                "Lucas",
                "Santos",
                "11144477735",
                "barbeiro02.seed",
                "lucas.seed@teste.com",
                senhaBarbeiro02
        );

        criarServicos(pedro, lucas);
        criarHorariosIniciais(pedro, lucas, clock);

        log.info("Seed de dados iniciais concluido.");
    }

    private void criarCliente() {

        String nomeUsuario = "cliente.seed";
        String email = "cliente.seed@teste.com";

        Usuario u;

        if (usuarioRepository.existsByNomeUsuario(nomeUsuario)) {

            u = (Usuario) usuarioRepository
                    .findByNomeUsuario(nomeUsuario)
                    .orElseThrow();

            if (!"CLIENTE".equals(u.getPapel().getAuthority())) {

                throw new IllegalStateException(
                        "Conflito de papel para usuario " + nomeUsuario);
            }

            log.info("Usuario cliente ja existe: {}", nomeUsuario);

        } else {

            usuarioService.registrarUsuario(
                    new UsuarioRequestDTO(
                            nomeUsuario,
                            email,
                            senhaCliente
                    )
            );

            u = (Usuario) usuarioRepository
                    .findByNomeUsuario(nomeUsuario)
                    .orElseThrow();

            u.setAtivo(true);

            usuarioRepository.save(u);
        }

        garantirEmail(email, u);

        if (clienteRepository
                .encontrarClientePeloUsuario(u.getId())
                .isEmpty()) {

            clienteService.cadastrarCliente(
                    new ClienteRequestDTO("Cliente", "Teste"),
                    u.getId()
            );
        }
    }

    private void criarAdmin() {

        String nomeUsuario = "admin.seed";
        String email = "admin.seed@teste.com";

        Usuario u;

        if (usuarioRepository.existsByNomeUsuario(nomeUsuario)) {

            u = (Usuario) usuarioRepository
                    .findByNomeUsuario(nomeUsuario)
                    .orElseThrow();

            if (!"ADMIN".equals(u.getPapel().getAuthority())) {

                throw new IllegalStateException(
                        "Conflito de papel para usuario " + nomeUsuario);
            }

            log.info("Usuario admin ja existe: {}", nomeUsuario);

        } else {

            Papel papelAdmin = papelService.encontrarPapel(
                    PapeisUsuario.ADMIM.getValor()
            );

            u = new Usuario();

            u.setNomeUsuario(nomeUsuario);
            u.setSenha(passwordEncoder.encode(senhaAdmin));
            u.setPapel(papelAdmin);
            u.setAtivo(true);

            usuarioRepository.save(u);
        }

        garantirEmail(email, u);
    }

    private Barbeiro criarBarbeiro(
            String nome,
            String sobreNome,
            String cpf,
            String nomeUsuario,
            String email,
            String senha) {

        Usuario u;

        if (usuarioRepository.existsByNomeUsuario(nomeUsuario)) {

            u = (Usuario) usuarioRepository
                    .findByNomeUsuario(nomeUsuario)
                    .orElseThrow();

            if (!"BARBEIRO".equals(u.getPapel().getAuthority())) {

                throw new IllegalStateException(
                        "Conflito de papel para usuario " + nomeUsuario);
            }

            log.info("Usuario barbeiro ja existe: {}", nomeUsuario);

            garantirEmail(email, u);

            return barbeiroRepository.findByUsuarioId(u.getId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Usuario sem barbeiro associado: " + nomeUsuario
                    ));
        }

        BarbeiroRequestDTO dto = new BarbeiroRequestDTO(
                nome,
                sobreNome,
                cpf,
                nomeUsuario,
                email,
                senha
        );

        barbeiroService.cadastrarBarbeiro(dto);

        u = (Usuario) usuarioRepository
                .findByNomeUsuario(nomeUsuario)
                .orElseThrow();

        garantirEmail(email, u);

        return barbeiroRepository.findByUsuarioId(u.getId())
                .orElseThrow();
    }

    private void garantirEmail(String email, Usuario usuario) {

        var emailExistente = emailRepository.findByEmail(email);

        if (emailExistente.isPresent()) {

            if (!emailExistente.get()
                    .getUsuario()
                    .getId()
                    .equals(usuario.getId())) {

                throw new IllegalStateException(
                        "Email pertence a outro usuario");
            }

        } else {

            emailService.cadastrarEmail(email, usuario);
        }
    }

    private void criarServicos(Barbeiro pedro, Barbeiro lucas) {

        Long idPedroUsuario = pedro.getUsuario().getId();
        Long idLucasUsuario = lucas.getUsuario().getId();

        Long idCabelo = buscarCategoria("Cabelo");
        Long idBarba = buscarCategoria("Barba");
        Long idSobrancelha = buscarCategoria("Sobrancelha");

        cadastrarServicoSeNaoExiste(
                "Corte masculino",
                35.0,
                idCabelo,
                idPedroUsuario
        );

        cadastrarServicoSeNaoExiste(
                "Barba tradicional",
                25.0,
                idBarba,
                idPedroUsuario
        );

        cadastrarServicoSeNaoExiste(
                "Corte degradê",
                45.0,
                idCabelo,
                idLucasUsuario
        );

        cadastrarServicoSeNaoExiste(
                "Design de sobrancelha",
                15.0,
                idSobrancelha,
                idLucasUsuario
        );
    }

    private Long buscarCategoria(String nome) {

        return categoriaRepository.findAll()
                .stream()
                .filter(categoria -> nome.equals(categoria.getNome()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Categoria nao encontrada: " + nome
                ))
                .getId();
    }

    private void cadastrarServicoSeNaoExiste(
            String nome,
            double preco,
            Long idCategoria,
            Long idUsuario) {

        var existente = servicoRepository.findByNomeServico(nome);

        if (existente.isPresent()) {

            if (!existente.get()
                    .getBarbeiro()
                    .getUsuario()
                    .getId()
                    .equals(idUsuario)) {

                throw new IllegalStateException(
                        "Conflito de titularidade do servico: " + nome);
            }

            log.info("Servico ja existe: {}", nome);

            return;
        }

        servicosService.cadastrarServico(
                new ServicoRequestDTO(
                        nome,
                        preco,
                        idCategoria
                ),
                idUsuario
        );
    }

    private void criarHorariosIniciais(
            Barbeiro pedro,
            Barbeiro lucas,
            Clock clock) {

        ControleSeed controle = controleSeedRepository
                .findById(ControleSeed.ID_FIXO)
                .orElseGet(() -> {

                    ControleSeed c = new ControleSeed();

                    c.setId(ControleSeed.ID_FIXO);
                    c.setHorariosIniciaisCriados(false);

                    return controleSeedRepository.save(c);
                });

        if (controle.isHorariosIniciaisCriados()) {

            log.info(
                    "Horarios iniciais ja foram criados anteriormente.");

            return;
        }

        LocalDateTime agora = LocalDateTime.now(clock);

        LocalDateTime base = agora
                .withSecond(0)
                .withNano(0);

        if (base.isBefore(agora)) {
            base = base.plusMinutes(1);
        }

        criarHorarioSeNaoExiste(pedro, base);

        criarHorarioSeNaoExiste(
                lucas,
                base.plusMinutes(30)
        );

        criarHorarioSeNaoExiste(
                pedro,
                base.plusMinutes(60)
        );

        controle.setHorariosIniciaisCriados(true);

        controleSeedRepository.save(controle);
    }

    private void criarHorarioSeNaoExiste(
            Barbeiro barbeiro,
            LocalDateTime dataHora) {

        Long idUsuario = barbeiro.getUsuario().getId();

        LocalDate data = dataHora.toLocalDate();
        LocalTime hora = dataHora.toLocalTime();

        if (horarioRepository
                .existsByBarbeiroIdAndDataHorarioAndHora(
                        barbeiro.getId(),
                        data,
                        hora
                )) {

            log.info(
                    "Horario ja existe para barbeiro {} em {} {}",
                    barbeiro.getId(),
                    data,
                    hora
            );

            return;
        }

        horarioService.cadastrar(
                new HorarioRequestDTO(data, hora),
                idUsuario
        );
    }
}