package com.rufood.model;

public final class Cobranca {
  private Cobranca() {
  }

  public static double calculaFrete(Endereco endereco1, Endereco endereco2) {
    double distancia = Endereco.calculaDistanciaEmKm(endereco1, endereco2);
    double valor = 5f + (1.5 * distancia);
    return valor;
  }
}
