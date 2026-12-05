package com.rufood.exception;

// Quantidade que não pode ser usada em um item: zero ou negativa.
public class QuantidadeInvalidaException extends RuntimeException {
  public QuantidadeInvalidaException(String msg) {
    super(msg);
  }
}
