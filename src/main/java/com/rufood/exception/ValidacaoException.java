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

public class ValidacaoException extends RufoodException {
    // Mensagem
    public ValidacaoException() {
        super("Dados inválidos. Confira os campos preenchidos e tente novamente.");
    }
    //construtor caso seja uma mensagem personalizada.
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}