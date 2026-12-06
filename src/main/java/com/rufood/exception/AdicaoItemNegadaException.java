package com.rufood.exception;

public class AdicaoItemNegadaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

  public AdicaoItemNegadaException(String msg) {
    super(msg);
  }
}
