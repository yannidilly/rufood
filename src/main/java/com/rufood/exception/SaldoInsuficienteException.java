package com.rufood.exception;

public class SaldoInsuficienteException extends RufoodException {
    private static final long serialVersionUID = 1L;

    // Mensagem padrão
    public SaldoInsuficienteException() {
        super("Saldo insuficiente para concluir o pedido. Adicione crédito e tente novamente.");
    }
    //construtor caso seja uma mensagem personalizada.
    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}