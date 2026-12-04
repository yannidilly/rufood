package com.rufood.exception;

public class ValidacaoException extends RuntimeException {
  public ValidacaoException() {
    super();
  }

  public ValidacaoException(String message) {
    super(message);
  }

  public ValidacaoException(String message, Throwable cause) {
    super(message, cause);
  }
}