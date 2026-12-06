package com.rufood.exception;

public class RecusaDoPedidoNegadaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

  public RecusaDoPedidoNegadaException() {
    super("Só é possível recusar um pedido com o status 'Aguardando aceite'");
  }
}
