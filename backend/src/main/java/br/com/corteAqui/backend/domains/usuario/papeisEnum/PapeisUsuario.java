package br.com.corteAqui.backend.domains.usuario.papeisEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PapeisUsuario {
    CLIENTE(Long.valueOf(1)),
    BARBEIRO(Long.valueOf(2)),
    ADMIM(Long.valueOf(3));

    private Long valor;
}
