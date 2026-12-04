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

/**
 * Exceção verificada lançada quando a exclusão de uma conta viola regras de integridade
 * (por exemplo, existência de pedidos em andamento vinculados ao usuário ou ausência de sessão).
 */
public class RemocaoContaException extends RufoodException {

    private static final long serialVersionUID = 1L;

    public RemocaoContaException() {
        super("Não é possível remover a conta no momento.");
    }

    public RemocaoContaException(String mensagem) {
        super(mensagem);
    }
}
