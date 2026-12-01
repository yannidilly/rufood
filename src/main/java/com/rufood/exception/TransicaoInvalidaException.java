package com.rufood.exception;

public class TransicaoInvalidaException extends RufoodException {
    // Mensagem padrão
    public TransicaoInvalidaException() {
        super("Essa mudança de situação não é permitida para o pedido no estado atual.");
    }

    //construtor caso seja uma mensagem personalizada.
    public TransicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}