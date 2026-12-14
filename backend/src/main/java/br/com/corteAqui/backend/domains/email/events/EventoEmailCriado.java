package br.com.corteAqui.backend.domains.email.events;

public record EventoEmailCriado(
        String mensagem,
        Long idUsuario
) {
}
