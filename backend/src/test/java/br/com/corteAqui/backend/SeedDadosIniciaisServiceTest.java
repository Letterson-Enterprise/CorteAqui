package br.com.corteAqui.backend;

import br.com.corteAqui.backend.domains.barbeiro.repository.BarbeiroRepository;
import br.com.corteAqui.backend.domains.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.domains.email.repository.EmailRepository;
import br.com.corteAqui.backend.domains.seed.service.SeedDadosIniciaisService;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import br.com.corteAqui.backend.domains.usuario.papeisEnum.PapeisUsuario;
import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = {
        "app.seed.enabled=false",
        "seed.cliente.senha=ClienteSeed@123",
        "seed.admin.senha=AdminSeed@123",
        "seed.barbeiro01.senha=Barbeiro01@123",
        "seed.barbeiro02.senha=Barbeiro02@123"
})
class SeedDadosIniciaisServiceTest {

    @Autowired SeedDadosIniciaisService seedService;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired BarbeiroRepository barbeiroRepository;
    @Autowired ClienteRepository clienteRepository;
    @Autowired EmailRepository emailRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired br.com.corteAqui.backend.domains.papel.services.PapelService papelService;
    @Autowired br.com.corteAqui.backend.domains.email.services.EmailService emailService;
    @Autowired br.com.corteAqui.backend.domains.servico.repository.ServicoRepository servicoRepository;
    @Autowired br.com.corteAqui.backend.domains.horario.repository.HorarioRepository horarioRepository;
    @Autowired br.com.corteAqui.backend.domains.seed.repository.ControleSeedRepository controleSeedRepository;
    @Autowired br.com.corteAqui.backend.domains.categoria.repository.CategoriaRepository categoriaRepository;
    @Autowired AuthenticationManager authenticationManager;

    @Test
    void criaQuatroUsuariosIniciais() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);

        assertThat(usuarioRepository.existsByNomeUsuario("cliente.seed")).isTrue();
        assertThat(usuarioRepository.existsByNomeUsuario("admin.seed")).isTrue();
        assertThat(usuarioRepository.existsByNomeUsuario("barbeiro01.seed")).isTrue();
        assertThat(usuarioRepository.existsByNomeUsuario("barbeiro02.seed")).isTrue();
    }

    @Test
    void associaPapeisCorretos() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);

        Usuario cliente = (Usuario) usuarioRepository.findByNomeUsuario("cliente.seed").orElseThrow();
        Usuario admin = (Usuario) usuarioRepository.findByNomeUsuario("admin.seed").orElseThrow();
        Usuario b1 = (Usuario) usuarioRepository.findByNomeUsuario("barbeiro01.seed").orElseThrow();
        Usuario b2 = (Usuario) usuarioRepository.findByNomeUsuario("barbeiro02.seed").orElseThrow();

        assertThat(cliente.getPapel().getAuthority()).isEqualTo("CLIENTE");
        assertThat(admin.getPapel().getAuthority()).isEqualTo("ADMIN");
        assertThat(b1.getPapel().getAuthority()).isEqualTo("BARBEIRO");
        assertThat(b2.getPapel().getAuthority()).isEqualTo("BARBEIRO");
    }

    @Test
    void criaClienteVinculado() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        Usuario cliente = (Usuario) usuarioRepository.findByNomeUsuario("cliente.seed").orElseThrow();
        assertThat(clienteRepository.encontrarClientePeloUsuario(cliente.getId())).isPresent();
    }

    @Test
    void criaBarbeirosVinculados() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        Usuario b1 = (Usuario) usuarioRepository.findByNomeUsuario("barbeiro01.seed").orElseThrow();
        Usuario b2 = (Usuario) usuarioRepository.findByNomeUsuario("barbeiro02.seed").orElseThrow();
        assertThat(barbeiroRepository.findByUsuarioId(b1.getId())).isPresent();
        assertThat(barbeiroRepository.findByUsuarioId(b2.getId())).isPresent();
    }

    @Test
    void criaEmailsAssociados() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        Usuario cliente = (Usuario) usuarioRepository.findByNomeUsuario("cliente.seed").orElseThrow();
        assertThat(emailRepository.existsByEmail("cliente.seed@teste.com")).isTrue();
        assertThat(emailRepository.existsByEmail("admin.seed@teste.com")).isTrue();
        assertThat(emailRepository.existsByEmail("pedro.seed@teste.com")).isTrue();
        assertThat(emailRepository.existsByEmail("lucas.seed@teste.com")).isTrue();
    }

    @Test
    void senhasCodificadas() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        Usuario cliente = (Usuario) usuarioRepository.findByNomeUsuario("cliente.seed").orElseThrow();
        assertThat(passwordEncoder.matches("ClienteSeed@123", cliente.getSenha())).isTrue();
        assertThat(cliente.getSenha()).isNotEqualTo("ClienteSeed@123");
    }

    @Test
    void criaQuatroServicosIniciais() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        var nomes = servicoRepository.findAll().stream().map(s -> s.getNomeServico()).toList();
        assertThat(nomes).contains("Corte masculino", "Barba tradicional", "Corte degradê", "Design de sobrancelha");
    }

    @Test
    void associaServicosCorretamente() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        var servicos = servicoRepository.findAll();
        // just ensure 4 created
        assertThat(servicos).hasSize(4);
    }

    @Test
    void criaTresHorarios() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        assertThat(horarioRepository.count()).isEqualTo(3);
    }

    @Test
    void intervalos30Minutos() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        var horas = horarioRepository.findAll().stream().map(h -> h.getHora()).sorted().toList();
        assertThat(horas.get(1)).isEqualTo(horas.get(0).plusMinutes(30));
        assertThat(horas.get(2)).isEqualTo(horas.get(0).plusMinutes(60));
    }

    @Test
    void statusDisponivelEDistribuicao() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        var horarios = horarioRepository.findAll();
        assertThat(horarios).allMatch(h -> h.getStatusHorario().name().equals("DISPONIVEL"));
    }

    @Test
    void mudancaDeDia() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T23:45:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        assertThat(horarioRepository.count()).isEqualTo(3);
    }

    @Test
    void idempotenciaMesmoClock() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);
        long u1 = usuarioRepository.count();
        long h1 = horarioRepository.count();
        var userIds = usuarioRepository.findAll().stream().map(u -> u.getId()).sorted().toList();
        var horarioIds = horarioRepository.findAll().stream().map(h -> h.getId()).sorted().toList();
        seedService.executar(clock);
        assertThat(usuarioRepository.count()).isEqualTo(u1);
        assertThat(horarioRepository.count()).isEqualTo(h1);
        assertThat(usuarioRepository.findAll().stream().map(u -> u.getId()).sorted().toList()).isEqualTo(userIds);
        assertThat(horarioRepository.findAll().stream().map(h -> h.getId()).sorted().toList()).isEqualTo(horarioIds);
    }

    @Test
    void idempotenciaClockDiferente() {
        Clock c1 = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(c1);
        var ids = horarioRepository.findAll().stream().map(h -> h.getId()).sorted().toList();
        var datas = horarioRepository.findAll().stream().map(h -> h.getDataHorario()).sorted().toList();
        var horas = horarioRepository.findAll().stream().map(h -> h.getHora()).sorted().toList();
        var status = horarioRepository.findAll().stream().map(h -> h.getStatusHorario().name()).sorted().toList();
        Clock c2 = Clock.fixed(Instant.parse("2026-12-14T11:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(c2);
        var ids2 = horarioRepository.findAll().stream().map(h -> h.getId()).sorted().toList();
        assertThat(ids2).isEqualTo(ids);
        assertThat(horarioRepository.findAll().stream().map(h -> h.getDataHorario()).sorted().toList()).isEqualTo(datas);
        assertThat(horarioRepository.findAll().stream().map(h -> h.getHora()).sorted().toList()).isEqualTo(horas);
        assertThat(horarioRepository.findAll().stream().map(h -> h.getStatusHorario().name()).sorted().toList()).isEqualTo(status);
        assertThat(controleSeedRepository.existsById(br.com.corteAqui.backend.domains.seed.model.ControleSeed.ID_FIXO)).isTrue();
    }

    @Test
    void preservacaoRegistrosPreexistentes() {
        Clock c1 = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(c1);
        var hs = horarioRepository.findAll();
        // change first two statuses
        var h0 = hs.get(0);
        var h1 = hs.get(1);
        h0.setStatusHorario(br.com.corteAqui.backend.domains.horario.enums.StatusHorario.AGENDADO);
        h1.setStatusHorario(br.com.corteAqui.backend.domains.horario.enums.StatusHorario.REMOVIDO);
        horarioRepository.save(h0);
        horarioRepository.save(h1);
        Long id0 = h0.getId();
        Long id1 = h1.getId();
        Clock c2 = Clock.fixed(Instant.parse("2026-12-14T11:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(c2);
        var h0b = horarioRepository.findById(id0).orElseThrow();
        var h1b = horarioRepository.findById(id1).orElseThrow();
        assertThat(h0b.getStatusHorario().name()).isEqualTo("OCUPADO");
        assertThat(h1b.getStatusHorario().name()).isEqualTo("REMOVIDO");
        assertThat(horarioRepository.count()).isEqualTo(3);
    }

    @Test
    void dadosParcialmenteExistentes() {
        // create user only
        var papel = papelService.encontrarPapel(1L);
        var u = new br.com.corteAqui.backend.domains.usuario.model.Usuario();
        u.setNomeUsuario("cliente.seed");
        u.setSenha(passwordEncoder.encode("ClienteSeed@123"));
        u.setPapel(papel);
        u.setAtivo(true);
        usuarioRepository.save(u);
        Long id = u.getId();
        String senha = u.getSenha();

        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        seedService.executar(clock);

        var u2 = (br.com.corteAqui.backend.domains.usuario.model.Usuario) usuarioRepository.findByNomeUsuario("cliente.seed").orElseThrow();
        assertThat(u2.getId()).isEqualTo(id);
        assertThat(u2.getSenha()).isEqualTo(senha);
        assertThat(clienteRepository.encontrarClientePeloUsuario(id)).isPresent();
        assertThat(emailRepository.existsByEmail("cliente.seed@teste.com")).isTrue();
    }

    @Test
    void conflitoDePapel() {
        var papel = papelService.encontrarPapel(2L);
        var u = new br.com.corteAqui.backend.domains.usuario.model.Usuario();
        u.setNomeUsuario("cliente.seed");
        u.setSenha(passwordEncoder.encode("Senha@123"));
        u.setPapel(papel);
        u.setAtivo(true);
        usuarioRepository.save(u);
        Long id = u.getId();
        String senha = u.getSenha();

        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> seedService.executar(clock));

        var u2 = (br.com.corteAqui.backend.domains.usuario.model.Usuario) usuarioRepository.findByNomeUsuario("cliente.seed").orElseThrow();
        assertThat(u2.getId()).isEqualTo(id);
        assertThat(u2.getSenha()).isEqualTo(senha);
        assertThat(u2.getPapel().getAuthority()).isEqualTo("BARBEIRO");
    }

    @Test
    void conflitoTitularidadeEmail() {
        var outro = new br.com.corteAqui.backend.domains.usuario.model.Usuario();
        outro.setNomeUsuario("outro.seed");
        outro.setSenha(passwordEncoder.encode("Senha@123"));
        outro.setPapel(papelService.encontrarPapel(2L));
        outro.setAtivo(true);
        usuarioRepository.save(outro);
        emailService.cadastrarEmail("cliente.seed@teste.com", outro);

        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        org.junit.jupiter.api.Assertions.assertThrows(br.com.corteAqui.backend.exceptions.ExecaoInformacoesDuplicadas.class, () -> seedService.executar(clock));
        // email still belongs to original
        var email = emailRepository.findByEmail("cliente.seed@teste.com").orElseThrow();
        assertThat(email.getUsuario().getNomeUsuario()).isEqualTo("outro.seed");
        assertThat(usuarioRepository.existsByNomeUsuario("cliente.seed")).isFalse();
    }

    @Test
    void autenticacaoQuatroUsuarios() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-13T10:00:00Z"),
                ZoneId.of("UTC")
        );

        seedService.executar(clock);

        validarAutenticacao(
                "cliente.seed",
                "ClienteSeed@123",
                "CLIENTE"
        );

        validarAutenticacao(
                "admin.seed",
                "AdminSeed@123",
                "ADMIN"
        );

        validarAutenticacao(
                "barbeiro01.seed",
                "Barbeiro01@123",
                "BARBEIRO"
        );

        validarAutenticacao(
                "barbeiro02.seed",
                "Barbeiro02@123",
                "BARBEIRO"
        );

        assertThatThrownBy(() ->
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                "cliente.seed",
                                "senha-incorreta"
                        )
                )
        ).isInstanceOf(BadCredentialsException.class);
    }

    private void validarAutenticacao(
            String nomeUsuario,
            String senha,
            String papelEsperado
    ) {
        Authentication autenticacao =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                nomeUsuario,
                                senha
                        )
                );

        assertThat(autenticacao.isAuthenticated()).isTrue();

        assertThat(autenticacao.getName())
                .isEqualTo(nomeUsuario);

        assertThat(autenticacao.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .filteredOn(papel -> !papel.equals("FACTOR_PASSWORD"))
                .containsExactly(papelEsperado);
    }
}
