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