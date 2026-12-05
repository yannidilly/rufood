package com.rufood.exception;

public class QuantidadeNegativaException extends QuantidadeInvalidaException {
  public QuantidadeNegativaException(String campo) {
    super("Não é permitido o cadastro de uma quantidade negativa em " + campo);
  }
}
