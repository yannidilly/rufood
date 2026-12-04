package com.rufood.exception;

public class PersistenciaException extends RufoodException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem);
        initCause(causa); // RufoodException só aceita a mensagem no construtor
    }
}
