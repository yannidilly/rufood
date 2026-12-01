package com.rufood.model;

public enum StatusPedido {
  AGUARDANDO_ACEITE(Restaurante.class),
  EM_PREPARO(Restaurante.class),
  EM_ENTREGA(Motoboy.class),
  ENTREGUE(Cliente.class),
  CANCELADO(Restaurante.class);

  private final Class<? extends Usuario> tipoResponsavel;
  private StatusPedido proximo;

  static {
    AGUARDANDO_ACEITE.proximo = EM_PREPARO;
    EM_PREPARO.proximo = EM_ENTREGA;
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
