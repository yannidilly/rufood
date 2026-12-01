package com.rufood.exception;

public class SaldoInsuficienteException extends RufoodException {
    // Mensagem padrão
    public SaldoInsuficienteException() {
        super("Saldo insuficiente para concluir o pedido. Adicione crédito e tente novamente.");
    }
    //construtor caso seja uma mensagem personalizada.
    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}