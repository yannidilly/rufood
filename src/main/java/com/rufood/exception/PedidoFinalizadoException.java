package com.rufood.exception;

public class PedidoFinalizadoException extends RuntimeException {
  public PedidoFinalizadoException() {
    super("Não é permitido avançar um pedido já finalizado");
  }
}
