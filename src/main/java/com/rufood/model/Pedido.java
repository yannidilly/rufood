package com.rufood.model;

import java.util.ArrayList;
import java.util.List;

public class Pedido {
  private List<Item> itens;
  private Motoboy motoboy;
  private Cliente cliente;
  private Cupom cupom;

  // Cupom é um parâmetro opcional, se não passar nada vai funcionar como null
  public Pedido(Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom) {
    this.itens = new ArrayList<>();
    this.motoboy = motoboy;
    this.cliente = cliente;
    this.cupom = cupom;
  }

  public void addItem(Item item) {
    itens.add(item);
  }

  public int getVolume() {
    int total = 0;
    for (Item item : itens) {
      total += item.getQuantidade();
    }
    return total;
  }

  public double getTotal() {
    double total = 0;
    for (Item item : itens) {
      total += item.getPreco();
    }
    double frete = Endereco.calculaDistanciaEmKm(motoboy.getEndereco(), cliente.getEndereco());

    if (cupom != null) {
      return total + frete - cupom.getDesconto();
    }
    return total + frete;
  }
}
