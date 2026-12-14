package br.com.corteAqui.backend;

import br.com.corteAqui.backend.domains.horario.services.HorarioService;
import br.com.corteAqui.backend.domains.seed.service.SeedDadosIniciaisService;
import br.com.corteAqui.backend.domains.barbeiro.repository.BarbeiroRepository;
import br.com.corteAqui.backend.domains.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.domains.email.repository.EmailRepository;
import br.com.corteAqui.backend.domains.horario.repository.HorarioRepository;
import br.com.corteAqui.backend.domains.seed.model.ControleSeed;
import br.com.corteAqui.backend.domains.seed.repository.ControleSeedRepository;
import br.com.corteAqui.backend.domains.servico.repository.ServicoRepository;
import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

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
class SeedRollbackIntegrationTest {

    @Autowired SeedDadosIniciaisService seedService;
    @MockitoSpyBean HorarioService horarioService;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired ClienteRepository clienteRepository;
    @Autowired BarbeiroRepository barbeiroRepository;
    @Autowired EmailRepository emailRepository;
    @Autowired ServicoRepository servicoRepository;
    @Autowired HorarioRepository horarioRepository;
    @Autowired ControleSeedRepository controleSeedRepository;

    @Test
    void rollbackEmCasoDeFalha() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        long u0 = usuarioRepository.count();
        long c0 = clienteRepository.count();
        long b0 = barbeiroRepository.count();
        long e0 = emailRepository.count();
        long s0 = servicoRepository.count();
        long h0 = horarioRepository.count();
        long cs0 = controleSeedRepository.count();

        org.mockito.Mockito.doThrow(new IllegalStateException("falha controlada"))
                .when(horarioService)
                .cadastrar(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyLong());

        assertThatThrownBy(() -> seedService.executar(clock))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("falha controlada");

        verify(horarioService).cadastrar(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyLong());

        assertThat(usuarioRepository.count()).isEqualTo(u0);
        assertThat(clienteRepository.count()).isEqualTo(c0);
        assertThat(barbeiroRepository.count()).isEqualTo(b0);
        assertThat(emailRepository.count()).isEqualTo(e0);
        assertThat(servicoRepository.count()).isEqualTo(s0);
        assertThat(horarioRepository.count()).isEqualTo(h0);
        assertThat(controleSeedRepository.count()).isEqualTo(cs0);
    }
}
