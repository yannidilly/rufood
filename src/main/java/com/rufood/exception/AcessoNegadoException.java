package com.rufood.exception;

// Usuário tentou ver ou fazer algo que pertence a outro usuário.
public class AcessoNegadoException extends RufoodException {
    private static final long serialVersionUID = 1L;

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
