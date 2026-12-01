package com.rufood.exception;

public class SaldoInsuficienteException extends RufoodException {
    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}