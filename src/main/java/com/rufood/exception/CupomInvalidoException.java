//Exeception simples para cupom invalido
package com.rufood.exception;
public class CupomInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public CupomInvalidoException(String mensagem) {
        super(mensagem);
    }
}