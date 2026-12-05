package com.rufood.model;

import com.rufood.exception.QuantidadeInvalidaException;
import com.rufood.exception.QuantidadeNegativaException;

public class Item {
  private Produto produto;
  private int quantidade;

  public Item(Produto produto, int quantidade) {
    this.produto = produto;
    if (quantidade < 0) {
      throw new QuantidadeNegativaException("quantidade");
    }
    if (quantidade == 0) {
      throw new QuantidadeInvalidaException("A quantidade do item deve ser maior que zero");
    }
    this.quantidade = quantidade;
  }

  public double getPreco() {
    return produto.getPreco() * quantidade;
  }

  public double getPrecoUnitario() {
    return produto.getPreco();
  }

  public Produto getProduto() {
    Produto copiaProduto = this.produto;
    return copiaProduto;
  }

  public int getQuantidade() {
    return quantidade;
  }
}
