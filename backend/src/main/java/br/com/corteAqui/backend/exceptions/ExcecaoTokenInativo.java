package br.com.corteAqui.backend.exceptions;

public class ExcecaoTokenInativo extends ExcecaoCustomizada {

    public ExcecaoTokenInativo(String mensagem, String tipo) {
        super(mensagem, tipo);
    }
}
