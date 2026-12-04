package com.rufood.exception;

public class PedidoFinalizadoException extends RuntimeException {
  public PedidoFinalizadoException() {
    super("Não é possível alterar um pedido já finalizado.");
  }

  public PedidoFinalizadoException(String message) {
    super(message);
  }

  public PedidoFinalizadoException(String message, Throwable cause) {
    super(message, cause);
  }
}