package com.rufood.exception;

public class ItemInvalidoException extends RuntimeException {
  public ItemInvalidoException() {
    super();
  }

  public ItemInvalidoException(String message) {
    super(message);
  }

  public ItemInvalidoException(String message, Throwable cause) {
    super(message, cause);
  }
}