package com.rufood.exception;

public class QuantidadeNegativaException extends RuntimeException {
  public QuantidadeNegativaException(String campo) {
    super("Não é permitido o cadastro de uma quantidade negativa em " + campo);
  }
}
