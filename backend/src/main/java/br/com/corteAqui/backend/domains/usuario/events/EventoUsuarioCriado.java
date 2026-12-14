package br.com.corteAqui.backend.domains.usuario.events;

import br.com.corteAqui.backend.domains.usuario.model.Usuario;

public record EventoUsuarioCriado(
        Usuario usuarioCriado,
        String emailUsuarioCriado,
        String mensagem
) {
}
