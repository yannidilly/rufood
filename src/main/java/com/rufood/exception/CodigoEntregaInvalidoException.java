package com.rufood.exception;

public class CodigoEntregaInvalidoException extends RufoodException {
    private static final long serialVersionUID = 1L;

    // Mensagem padrão
    public CodigoEntregaInvalidoException() {
        super("Código de entrega inválido. Confira o código com o cliente e tente novamente.");
    }

   
    public CodigoEntregaInvalidoException(String mensagem) {
        super(mensagem);
    }
}
