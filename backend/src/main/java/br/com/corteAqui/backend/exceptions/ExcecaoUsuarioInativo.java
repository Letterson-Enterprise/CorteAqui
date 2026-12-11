package br.com.corteAqui.backend.exceptions;

public class ExcecaoUsuarioInativo extends ExcecaoCustomizada {

    public ExcecaoUsuarioInativo(String mensagem, String tipo) {
        super(mensagem, tipo);
    }

}

