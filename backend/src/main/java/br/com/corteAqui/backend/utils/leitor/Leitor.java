package br.com.corteAqui.backend.utils.leitor;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Leitor {
    public static String carregarConteudoHtml() throws IOException {
        ClassPathResource resource = null;
        try {
            resource = new ClassPathResource("templates/index.html");
        } catch (Exception e) {
            throw new IOException("Error durante execução: " + e.getMessage());
        }

        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }
}
