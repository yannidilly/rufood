package com.rufood.model;

import com.rufood.exception.QuantidadeNegativaException;

public class Item {
  private Produto produto;
  private int quantidade;

  public Item(Produto produto, int quantidade) {
    this.produto = produto;
    if (quantidade < 0) {
      throw new QuantidadeNegativaException("quantidade");
    }
    this.quantidade = quantidade;
  }

  public Produto getProduto() {
    return produto;
  }

  public double getPreco() {
    return produto.getPreco() * quantidade;
  }

  public int getQuantidade() {
    return quantidade;
  }
}
