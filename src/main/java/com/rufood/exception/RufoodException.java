package com.rufood.exception;

public class RufoodException extends Exception {
    public RufoodException(String mensagem){
        super(mensagem);
    }

    public RufoodException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    
}
