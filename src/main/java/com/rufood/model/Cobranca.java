/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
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
