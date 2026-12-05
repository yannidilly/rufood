package com.rufood.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.rufood.exception.ItemInvalidoException;

public class Pedido {
  private static int proximoId;

  private final int id;
  private List<Item> itens;
  private Motoboy motoboy;
  private Cliente cliente;
  private Cupom cupom;
  private Restaurante restaurante;
  private Endereco endereco;
  private SituacaoPedido situacao;
  private String codigoEntrega;

  // Cupom é um parâmetro opcional, se não passar nada vai funcionar como null
  public Pedido(Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom, Restaurante restaurante) {
    this.id = ++proximoId;
    this.situacao = new SituacaoPedido();
    this.codigoEntrega = gerarCodigoEntrega();
    this.itens = new ArrayList<>();
    this.motoboy = motoboy;
    this.cliente = cliente;
    this.cupom = cupom;
    this.restaurante = restaurante;
    this.endereco = endereco;
  }

  public Pedido(int id, Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom,
      Restaurante restaurante, List<Item> itens, SituacaoPedido situacao, String codigoEntrega) {
    this.id = id;
    this.endereco = endereco;
    this.motoboy = motoboy;
    this.cliente = cliente;
    this.cupom = cupom;
    this.restaurante = restaurante;
    this.itens = new ArrayList<>(itens);
    this.situacao = situacao;
    this.codigoEntrega = codigoEntrega;
    if (id > proximoId) {
      proximoId = id;
    }
  }

  private static String gerarCodigoEntrega() {
    return String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
  }

  public void addItem(Item item) throws ItemInvalidoException {
    // verificar se o produto do item existe naquele restaurante,
    // se não existir não adiciona e lança o erro, depende de DOM-04
    itens.add(item);
  }

  public int getVolume() {
    int total = 0;
    for (Item item : itens) {
      total += item.getQuantidade();
    }
    return total;
  }

  public double getSubtotal() {
    double total = 0;
    for (Item item : itens) {
      total += item.getPreco();
    }
    return total;
  }

  public double getFrete() {
    return Cobranca.calculaFrete(restaurante.getEndereco(), endereco);
  }

  public double getDesconto() {
    if (cupom == null) {
      return 0;
    }
    return cupom.calcularDesconto(BigDecimal.valueOf(getSubtotal())).doubleValue();
  }

  public double getTotal() {
    double total = getSubtotal() - getDesconto() + getFrete();
    return Math.max(0, total);
  }

  public int getId() {
    return id;
  }

  public SituacaoPedido getSituacao() {
    return situacao;
  }

  public Motoboy getMotoboy() {
    return motoboy;
  }

  public Cliente getCliente() {
    return cliente;
  }

  public String getCodigoEntrega() {
    return codigoEntrega;
  }

  public Cupom getCupom() {
    return cupom;
  }

  public Restaurante getRestaurante() {
    return restaurante;
  }

  public Endereco getEndereco() {
    return endereco;
  }

  public List<Item> getItens() {
    return Collections.unmodifiableList(itens);
  }
}
