package com.rufood.exception;

public class AvancoStatusNegadoException extends RuntimeException {
  public AvancoStatusNegadoException(String nomeDoTipoDeUsuario) {
    super("O usuário do tipo: " + nomeDoTipoDeUsuario + " não está autorizado avançar o status desse pedido");
  }
}
