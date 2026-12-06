package com.rufood.exception;

public class PedidoFinalizadoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

  public PedidoFinalizadoException() {
    super("Não é permitido avançar um pedido já finalizado");
  }
}
