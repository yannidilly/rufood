package com.rufood.exception;

public class RestauranteFechadoException extends RufoodException {
    private static final long serialVersionUID = 1L;

    // Mensagem padrão
    public RestauranteFechadoException() {
        super("O restaurante está fechado no momento. Tente novamente no horário de funcionamento.");
    }
    //construtor caso seja uma mensagem personalizada.
    public RestauranteFechadoException(String mensagem) {
        super(mensagem);
    }
}
