package com.rufood.model;

import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.PedidoFinalizadoException;
import com.rufood.exception.RecusaDoPedidoNegadaException;

public class SituacaoPedido {
  private StatusPedido status;

  public SituacaoPedido() {
    this.status = StatusPedido.PREENCHENDO_PEDIDO;
  }

  public SituacaoPedido(StatusPedido status) {
    if (status == null) {
      throw new IllegalArgumentException("Informe o status do pedido");
    }
    this.status = status;
  }

  public void avancarStatus(Usuario responsavel) {
    if (status.getTipoResponsavel() != null && !status.getTipoResponsavel().isInstance(responsavel)) {
      String msg = "O usuário do tipo: " + responsavel.getClass().getSimpleName()
          + " não está autorizado avançar o status desse pedido";
      throw new AvancoStatusNegadoException(msg);
    }
    if (status.pedidoCancelado()) {
      throw new AvancoStatusNegadoException("Não é possível avançar o status de um pedido cancelado");
    }
    if (status.pedidoFinalizado()) {
      throw new PedidoFinalizadoException();
    }
    this.status = status.getProximo();
  }

  public void recusarPedido() {
    if (this.status != StatusPedido.AGUARDANDO_ACEITE) {
      throw new RecusaDoPedidoNegadaException();
    }
    this.status = StatusPedido.CANCELADO;
  }

  public StatusPedido getStatus() {
    return status;
  }
}
