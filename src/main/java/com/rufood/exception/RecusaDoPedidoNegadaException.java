package com.rufood.exception;

public class RecusaDoPedidoNegadaException extends RuntimeException {
  public RecusaDoPedidoNegadaException() {
    super("O pedido só pode ser recusado enquanto estiver aguardando aceite.");
  }

  public RecusaDoPedidoNegadaException(String message) {
    super(message);
  }

  public RecusaDoPedidoNegadaException(String message, Throwable cause) {
    super(message, cause);
  }
}