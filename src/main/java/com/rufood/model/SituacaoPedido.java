package com.rufood.model;

import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.PedidoFinalizadoException;
import com.rufood.exception.RecusaDoPedidoNegadaException;

public class SituacaoPedido {
  private StatusPedido status;

  public SituacaoPedido() {
    this.status = StatusPedido.AGUARDANDO_ACEITE;
  }

  // Restauração a partir do arquivo: devolve o pedido exatamente na situação gravada,
  // sem passar pela validação de transição.
  public SituacaoPedido(StatusPedido status) {
    this.status = status;
  }

  public StatusPedido getStatus() {
    return status;
  }

  public void avancarStatus(Usuario responsavel) {
    if (!status.getTipoResponsavel().isInstance(responsavel)) {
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
}