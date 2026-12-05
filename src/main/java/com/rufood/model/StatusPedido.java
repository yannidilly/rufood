package com.rufood.model;

public enum StatusPedido {
  PREENCHENDO_PEDIDO(Cliente.class),
  AGUARDANDO_ACEITE(Restaurante.class),
  EM_PREPARO(Restaurante.class),
  AGUARDANDO_RETIRADA(Motoboy.class),
  EM_ENTREGA(Cliente.class),
  ENTREGUE(null),
  CANCELADO(null);

  private final Class<? extends Usuario> tipoResponsavel;
  private StatusPedido proximo;

  static {
    PREENCHENDO_PEDIDO.proximo = AGUARDANDO_ACEITE;
    AGUARDANDO_ACEITE.proximo = EM_PREPARO;
    EM_PREPARO.proximo = AGUARDANDO_RETIRADA;
    AGUARDANDO_RETIRADA.proximo = EM_ENTREGA;
    EM_ENTREGA.proximo = ENTREGUE;
    ENTREGUE.proximo = null;
    CANCELADO.proximo = null;
  }

  StatusPedido(Class<? extends Usuario> tipoResponsavel) {
    this.tipoResponsavel = tipoResponsavel;
  }

  public Class<? extends Usuario> getTipoResponsavel() {
    return tipoResponsavel;
  }

  public StatusPedido getProximo() {
    return this.proximo;
  }

  public boolean pedidoFinalizado() {
    if (this == StatusPedido.ENTREGUE) {
      return true;
    }
    return false;
  }

  public boolean pedidoCancelado() {
    if (this == StatusPedido.CANCELADO) {
      return true;
    }
    return false;
  }
}
