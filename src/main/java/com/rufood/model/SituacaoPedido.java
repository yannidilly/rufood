package com.rufood.model;

import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.PedidoFinalizadoException;

public class SituacaoPedido {
  private StatusPedido status;

  public SituacaoPedido() {
    this.status = StatusPedido.AGUARDANDO_ACEITE;
  }

  public void avancarStatus(Usuario responsavel) {
    if (!status.getTipoResponsavel().isInstance(responsavel)) {
      throw new AvancoStatusNegadoException(responsavel.getClass().getSimpleName());
    }
    if (status.pedidoFinalizado()) {
      throw new PedidoFinalizadoException();
    }
    this.status = status.getProximo();
  }
}
