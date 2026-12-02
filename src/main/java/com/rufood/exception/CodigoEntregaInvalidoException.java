/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Herinque da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
package com.rufood.exception;

public class CodigoEntregaInvalidoException extends RufoodException {
    // Mensagem padrão
    public CodigoEntregaInvalidoException() {
        super("Código de entrega inválido. Confira o código com o cliente e tente novamente.");
    }

   
    public CodigoEntregaInvalidoException(String mensagem) {
        super(mensagem);
    }
}
