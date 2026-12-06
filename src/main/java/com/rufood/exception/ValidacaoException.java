package com.rufood.exception;

public class ValidacaoException extends RufoodException {
    private static final long serialVersionUID = 1L;

    // Mensagem
    public ValidacaoException() {
        super("Dados inválidos. Confira os campos preenchidos e tente novamente.");
    }
    //construtor caso seja uma mensagem personalizada.
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}