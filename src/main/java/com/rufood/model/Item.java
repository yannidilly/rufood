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

  public double getPreco() {
    return produto.getPreco() * quantidade;
  }

  public Produto getProduto() {
    Produto copiaProduto = this.produto;
    return copiaProduto;
  }

  public int getQuantidade() {
    return quantidade;
  }
}
