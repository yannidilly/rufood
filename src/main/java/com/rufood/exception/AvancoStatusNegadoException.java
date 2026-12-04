package com.rufood.exception;

public class AvancoStatusNegadoException extends RuntimeException {
  public AvancoStatusNegadoException() {
    super();
  }

  public AvancoStatusNegadoException(String message) {
    super(message);
  }

  public AvancoStatusNegadoException(String message, Throwable cause) {
    super(message, cause);
  }
}