package br.com.corteAqui.backend.config;

import br.com.corteAqui.backend.domains.seed.service.SeedDadosIniciaisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
@Profile({"dev", "test"})
public class SeedDadosIniciaisRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDadosIniciaisRunner.class);

    @Autowired private SeedDadosIniciaisService seedService;

    @Value("${app.seed.enabled:false}")
    private boolean enabled;

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            log.info("Seed de dados iniciais desabilitado.");
            return;
        }
        try {
            seedService.executar(Clock.systemDefaultZone());
        } catch (Exception e) {
            log.error("Falha na execucao do seed de dados iniciais.", e);
            throw e;
        }
    }
}
