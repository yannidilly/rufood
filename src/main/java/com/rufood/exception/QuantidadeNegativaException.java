package com.rufood.exception;

public class QuantidadeNegativaException extends QuantidadeInvalidaException {
    private static final long serialVersionUID = 1L;

  public QuantidadeNegativaException(String campo) {
    super("Não é permitido o cadastro de uma quantidade negativa em " + campo);
  }
}
