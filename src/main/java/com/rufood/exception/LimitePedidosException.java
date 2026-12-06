package com.rufood.exception;

public class LimitePedidosException extends RufoodException {
    private static final long serialVersionUID = 1L;

    // Mensagem padrão
    public LimitePedidosException() {
        super("O restaurante atingiu o limite de pedidos em andamento. Tente novamente em alguns minutos.");
    }
    //construtor caso seja uma mensagem personalizada.
    public  LimitePedidosException(String mensagem){
        super(mensagem);
    }
}
