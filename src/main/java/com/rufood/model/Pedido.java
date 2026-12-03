package com.rufood.model;

import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.ItemInvalidoException;

public class Pedido {
  private List<Item> itens;
  @SuppressWarnings("unused")
  private Motoboy motoboy;
  private Cliente cliente;
  private Cupom cupom;
  private Restaurante restaurante;
  private Endereco endereco;
  private SituacaoPedido situacao;

  // Cupom é um parâmetro opcional, se não passar nada vai funcionar como null
  public Pedido(Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom, Restaurante restaurante) {
    this.itens = new ArrayList<>();
    this.motoboy = motoboy;
    this.cliente = cliente;
    this.cupom = cupom;
    this.restaurante = restaurante;
    this.endereco = endereco;
    this.situacao = new SituacaoPedido();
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

  public double getTotal() {
    double total = 0;
    for (Item item : itens) {
      total += item.getPreco();
    }
    double frete = Cobranca.calculaFrete(restaurante.getEndereco(), endereco);
    // vai ser necessário refatorar a parte de cupom na DOM-07
    if (cupom != null) {
      total += frete - cupom.getDesconto();
    } else {
      total += frete;
    }
    if (total < 0) {
      return 0;
    }
    return total;
  }

  public void enviarPedidoAoRestaurante() {
    if (situacao.getStatus() != StatusPedido.PREENCHENDO_PEDIDO) {
      throw new AvancoStatusNegadoException(
          "Não é permitido enviar um pedido ao restaurante após ele já ter sido enviado");
    }
    situacao.avancarStatus(cliente);
  }
}
