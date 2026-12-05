package com.rufood.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.AdicaoItemNegadaException;
import com.rufood.exception.AlteracaoPedidoNegadaException;
import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.RestauranteFechadoException;

public class Pedido {
  private List<Item> itens;
  private Motoboy motoboy;
  private Cupom cupom;
  private Restaurante restaurante;
  private Endereco endereco;
  private SituacaoPedido situacao;

  public Pedido(Endereco endereco, Restaurante restaurante) {
    this.itens = new ArrayList<>();
    this.situacao = new SituacaoPedido();
    this.restaurante = restaurante;
    this.endereco = endereco;
  }

  public void addItem(Item item) throws ItemInvalidoException {
    if (situacao.getStatus() != StatusPedido.PREENCHENDO_PEDIDO) {
      throw new AdicaoItemNegadaException(
          "Não é permitido adicionar um item a um pedido que já foi enviado para o restaurante");
    }
    if (item == null) {
      throw new AdicaoItemNegadaException("Informe um item para adicionar ao pedido");
    }
    if (!restaurante.estaDisponivel(item.getProduto())) {
      throw new ItemInvalidoException();
    }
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

  public void avancarPedido(Usuario responsavel) throws RestauranteFechadoException, LimitePedidosException {
    if (itens.isEmpty()) {
      throw new AvancoStatusNegadoException("Não é permitido avançar o status com a lista de itens vazia");
    }
    if (situacao.getStatus() == StatusPedido.AGUARDANDO_RETIRADA) {
      throw new AvancoStatusNegadoException("Não é permitido retirar o pedido sem um motoboy, utilize retirarPedido()");
    }
    StatusPedido status = situacao.getStatus();
    boolean etapaDoRestaurante = status == StatusPedido.AGUARDANDO_ACEITE || status == StatusPedido.EM_PREPARO;
    if (etapaDoRestaurante && responsavel instanceof Restaurante && !this.restaurante.equals(responsavel)) {
      String msg = "Esse restaurante não está autorizado a avançar esse pedido";
      throw new AvancoStatusNegadoException(msg);
    }
    boolean pedidoEstaSendoEnviado = status == StatusPedido.PREENCHENDO_PEDIDO && responsavel instanceof Cliente;
    boolean pedidoEstaSendoAceito = status == StatusPedido.AGUARDANDO_ACEITE && responsavel instanceof Restaurante;
    if (pedidoEstaSendoEnviado) {
      restaurante.validarRecebimentoPedido();
    } else if (pedidoEstaSendoAceito) {
      restaurante.validarAceitePedido();
    }
    situacao.avancarStatus(responsavel);
    if (pedidoEstaSendoEnviado) {
      restaurante.registrarPedido(this);
    }
  }

  public void recusarPedido(Restaurante restaurante) {
    if (this.restaurante.equals(restaurante)) {
      situacao.recusarPedido();
    } else {
      String msg = "Esse usuário não está autorizado a cancelar esse pedido";
      throw new AvancoStatusNegadoException(msg);
    }
  }

  public StatusPedido getStatus() {
    return situacao.getStatus();
  }

  public Motoboy getMotoboy() {
    return motoboy;
  }

  public void setCupom(Cupom cupom) {
    if (situacao.getStatus() == StatusPedido.PREENCHENDO_PEDIDO) {
      this.cupom = cupom;
    } else {
      throw new AlteracaoPedidoNegadaException(
          "Não é permitido alterar o cupom de um pedido que já foi enviado para o restaurante");
    }
  }

  public void retirarPedido(Motoboy motoboy) {
    situacao.avancarStatus(motoboy);
    this.motoboy = motoboy;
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
