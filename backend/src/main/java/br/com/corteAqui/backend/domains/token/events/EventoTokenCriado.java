package br.com.corteAqui.backend.domains.token.events;

public record EventoTokenCriado(
        String mensagem,
        Long idUsuario,
        String tokenConfirmacao

) {
}
