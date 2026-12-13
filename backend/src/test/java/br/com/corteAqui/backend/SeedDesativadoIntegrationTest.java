package br.com.corteAqui.backend;

import br.com.corteAqui.backend.domains.seed.service.SeedDadosIniciaisService;
import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import br.com.corteAqui.backend.domains.servico.repository.ServicoRepository;
import br.com.corteAqui.backend.domains.horario.repository.HorarioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Clock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestPropertySource(properties = {
        "app.seed.enabled=false",
        "seed.cliente.senha=",
        "seed.admin.senha=",
        "seed.barbeiro01.senha=",
        "seed.barbeiro02.senha="
})
class SeedDesativadoIntegrationTest {

    @Autowired
    SeedDadosIniciaisService seedService;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    ServicoRepository servicoRepository;

    @Autowired
    HorarioRepository horarioRepository;

    @Test
    void naoDeveCriarDadosQuandoDesativado() {
        assertThat(usuarioRepository.count()).isZero();
        assertThat(servicoRepository.count()).isZero();
        assertThat(horarioRepository.count()).isZero();
    }

    @Test
    void deveRejeitarExecucaoSemCredenciais() {

        assertThatThrownBy(() ->
                seedService.executar(Clock.systemDefaultZone())
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Credenciais de seed nao configuradas.");

        assertThat(usuarioRepository.count()).isZero();
        assertThat(servicoRepository.count()).isZero();
        assertThat(horarioRepository.count()).isZero();
    }
}