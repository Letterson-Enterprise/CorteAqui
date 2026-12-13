package br.com.corteAqui.backend;

import br.com.corteAqui.backend.domains.usuario.repository.UsuarioRepository;
import br.com.corteAqui.backend.domains.barbeiro.repository.BarbeiroRepository;
import br.com.corteAqui.backend.domains.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.domains.servico.repository.ServicoRepository;
import br.com.corteAqui.backend.domains.horario.repository.HorarioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestPropertySource(properties = {
        "app.seed.enabled=true",
        "seed.cliente.senha=ClienteSeed@123",
        "seed.admin.senha=AdminSeed@123",
        "seed.barbeiro01.senha=Barbeiro01@123",
        "seed.barbeiro02.senha=Barbeiro02@123"
})
class SeedInicializacaoIntegrationTest {

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    BarbeiroRepository barbeiroRepository;

    @Autowired
    ClienteRepository clienteRepository;

    @Autowired
    ServicoRepository servicoRepository;

    @Autowired
    HorarioRepository horarioRepository;

    @Test
    void deveExecutarSeedAutomaticamenteNaInicializacao() {

        assertThat(usuarioRepository.count()).isEqualTo(4);

        assertThat(usuarioRepository.existsByNomeUsuario(
                "cliente.seed")).isTrue();

        assertThat(usuarioRepository.existsByNomeUsuario(
                "admin.seed")).isTrue();

        assertThat(usuarioRepository.existsByNomeUsuario(
                "barbeiro01.seed")).isTrue();

        assertThat(usuarioRepository.existsByNomeUsuario(
                "barbeiro02.seed")).isTrue();

        assertThat(clienteRepository.count()).isEqualTo(1);
        assertThat(barbeiroRepository.count()).isEqualTo(2);
        assertThat(servicoRepository.count()).isEqualTo(4);
        assertThat(horarioRepository.count()).isEqualTo(3);
    }
}