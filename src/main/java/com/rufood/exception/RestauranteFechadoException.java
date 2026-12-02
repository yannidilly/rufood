/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
package com.rufood.exception;

public class RestauranteFechadoException extends RufoodException {
    // Mensagem padrão
    public RestauranteFechadoException() {
        super("O restaurante está fechado no momento. Tente novamente no horário de funcionamento.");
    }
    //construtor caso seja uma mensagem personalizada.
    public RestauranteFechadoException(String mensagem) {
        super(mensagem);
    }
}
