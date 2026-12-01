/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.exception;

/**
 * Exceção verificada lançada quando um usuário buscado por identificador ou login não existe.
 */
public class UsuarioNaoEncontradoException extends Exception {

    private static final long serialVersionUID = 1L;

    public UsuarioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
