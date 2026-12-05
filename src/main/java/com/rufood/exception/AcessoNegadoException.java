package com.rufood.exception;

// Usuário tentou ver ou fazer algo que pertence a outro usuário.
public class AcessoNegadoException extends RufoodException {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
