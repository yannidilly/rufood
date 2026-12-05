package com.rufood.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.AdicaoItemNegadaException;
import com.rufood.exception.AlteracaoPedidoNegadaException;
import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.RestauranteFechadoException;

public class Pedido {
  private static int proximoId;
  private final int id;
  private final String codigoEntrega;
  private List<Item> itens;
  private final Cliente cliente;
  private Motoboy motoboy;
  private Cupom cupom;
  private Restaurante restaurante;
  private Endereco endereco;
  private SituacaoPedido situacao;

  public Pedido(Cliente cliente, Endereco endereco, Restaurante restaurante) {
    if (cliente == null) {
      throw new IllegalArgumentException("Informe o cliente do pedido");
    }
    this.cliente = cliente;
    this.id = ++proximoId;
    this.codigoEntrega = "";
    this.itens = new ArrayList<>();
    this.situacao = new SituacaoPedido();
    this.restaurante = restaurante;
    this.endereco = endereco;
  }

  // Restaura um pedido persistido mantendo suas referências e seu estado.
  public Pedido(int id, Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom,
      Restaurante restaurante, List<Item> itens, SituacaoPedido situacao, String codigoEntrega) {
    if (id <= 0 || cliente == null || restaurante == null || endereco == null || situacao == null) {
      throw new IllegalArgumentException("Dados obrigatórios do pedido são inválidos");
    }
    this.id = id;
    if (id > proximoId) {
      proximoId = id;
    }
    this.codigoEntrega = codigoEntrega == null ? "" : codigoEntrega;
    this.cliente = cliente;
    this.endereco = endereco;
    this.motoboy = motoboy;
    this.cupom = cupom;
    this.restaurante = restaurante;
    this.itens = itens == null ? new ArrayList<>() : new ArrayList<>(itens);
    this.situacao = situacao;
  }

  public int getId() {
    return id;
  }

  public SituacaoPedido getSituacao() {
    return situacao;
  }

  public String getCodigoEntrega() {
    return codigoEntrega;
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
    int posicao = posicaoDoProduto(item.getProduto());
    if (posicao >= 0) {
      Item atual = itens.get(posicao);
      itens.set(posicao, new Item(atual.getProduto(), atual.getQuantidade() + item.getQuantidade()));
    } else {
      itens.add(item);
    }
  }

  // Quantidade 0 remove o item do pedido
  public void alterarQuantidade(Produto produto, int quantidade) {
    exigirPreenchendo("Não é permitido alterar os itens de um pedido que já foi enviado para o restaurante");
    int posicao = exigirProdutoNoPedido(produto);
    if (quantidade == 0) {
      itens.remove(posicao);
      return;
    }
    itens.set(posicao, new Item(itens.get(posicao).getProduto(), quantidade));
  }

  public void removerItem(Produto produto) {
    exigirPreenchendo("Não é permitido remover itens de um pedido que já foi enviado para o restaurante");
    itens.remove(exigirProdutoNoPedido(produto));
  }

  private int posicaoDoProduto(Produto produto) {
    for (int i = 0; i < itens.size(); i++) {
      if (itens.get(i).getProduto().equals(produto)) {
        return i;
      }
    }
    return -1;
  }

  private int exigirProdutoNoPedido(Produto produto) {
    int posicao = produto == null ? -1 : posicaoDoProduto(produto);
    if (posicao < 0) {
      throw new AlteracaoPedidoNegadaException("Esse produto não está no pedido");
    }
    return posicao;
  }

  private void exigirPreenchendo(String mensagem) {
    if (situacao.getStatus() != StatusPedido.PREENCHENDO_PEDIDO) {
      throw new AlteracaoPedidoNegadaException(mensagem);
    }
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

  // Confere se o cupom é deste restaurante e está na validade antes de aplicar
  public void aplicarCupom(Cupom cupom, LocalDate hoje) throws CupomInvalidoException {
    exigirPreenchendo("Não é permitido alterar o cupom de um pedido que já foi enviado para o restaurante");
    if (cupom == null) {
      throw new CupomInvalidoException("Informe o cupom.");
    }
    cupom.aplicar(String.valueOf(restaurante.getId()), BigDecimal.valueOf(getSubtotal()), hoje);
    this.cupom = cupom;
  }

  public void removerCupom() {
    setCupom(null);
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

  public Cliente getCliente() {
    return cliente;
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
