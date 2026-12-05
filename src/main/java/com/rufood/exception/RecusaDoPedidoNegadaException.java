package com.rufood.exception;

public class RecusaDoPedidoNegadaException extends RuntimeException {
  public RecusaDoPedidoNegadaException() {
    super("Só é possível recusar um pedido com o status 'Aguardando aceite'");
  }
}
