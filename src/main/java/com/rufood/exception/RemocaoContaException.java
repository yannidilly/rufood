/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.exception;

/**
 * Exceção verificada lançada quando a exclusão de uma conta viola regras de integridade
 * (por exemplo, existência de pedidos em andamento vinculados ao usuário).
 */
public class RemocaoContaException extends Exception {

    private static final long serialVersionUID = 1L;

    public RemocaoContaException(String mensagem) {
        super(mensagem);
    }
}
