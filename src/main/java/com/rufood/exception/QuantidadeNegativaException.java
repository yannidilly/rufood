package com.rufood.exception;

public class QuantidadeNegativaException extends RuntimeException {
  public QuantidadeNegativaException() {
    super();
  }

  public QuantidadeNegativaException(String message) {
    super(message);
  }

  public QuantidadeNegativaException(String message, Throwable cause) {
    super(message, cause);
  }
}