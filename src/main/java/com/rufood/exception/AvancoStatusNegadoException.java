package com.rufood.exception;

public class AvancoStatusNegadoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

  public AvancoStatusNegadoException(String msg) {
    super(msg);
  }
}
