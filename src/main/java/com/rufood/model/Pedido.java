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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

import com.rufood.exception.AcessoNegadoException;
import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.AdicaoItemNegadaException;
import com.rufood.exception.AlteracaoPedidoNegadaException;
import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.RestauranteFechadoException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.util.Validador;

public class Pedido {
  private static int proximoId;
  // Código de 4 dígitos que o cliente informa ao motoboy na entrega
  private static final Supplier<String> GERADOR_CODIGO_ENTREGA =
      () -> String.format("%04d", ThreadLocalRandom.current().nextInt(10000));

  private List<Item> itens;
  private final int id;
  private final Cliente cliente;
  private final String codigoEntrega;
  private Motoboy motoboy;
  private Cupom cupom;
  private Restaurante restaurante;
  private Endereco endereco;
  private SituacaoPedido situacao;
  // REST-05: valor debitado do saldo do cliente na confirmação; é o que volta ao saldo se o pedido for recusado
  private double valorCobrado;
  // CLI-08 / MOT-05: gorjeta opcional ao motoboy e data real de encerramento da entrega
  private double gorjeta;
  private LocalDate dataEntrega;

  public Pedido(Cliente cliente, Endereco endereco, Restaurante restaurante) {
    this(cliente, endereco, restaurante, GERADOR_CODIGO_ENTREGA);
  }

  // Permite fixar o código de entrega nos testes
  Pedido(Cliente cliente, Endereco endereco, Restaurante restaurante, Supplier<String> geradorCodigoEntrega) {
    if (cliente == null) {
      throw new IllegalArgumentException("Informe o cliente do pedido");
    }
    this.id = ++proximoId;
    this.cliente = cliente;
    this.codigoEntrega = geradorCodigoEntrega.get();
    this.itens = new ArrayList<>();
    this.situacao = new SituacaoPedido();
    this.restaurante = restaurante;
    this.endereco = endereco;
  }

  public Pedido(Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom, Restaurante restaurante) {
    this(cliente, endereco, restaurante);
    this.motoboy = motoboy;
    this.cupom = cupom;
  }

  public Pedido(int id, Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom,
      Restaurante restaurante, List<Item> itens, SituacaoPedido situacao, String codigoEntrega,
      double valorCobrado) {
    this(id, endereco, motoboy, cliente, cupom, restaurante, itens, situacao, codigoEntrega,
        valorCobrado, 0.0, null);
  }

  public Pedido(int id, Endereco endereco, Motoboy motoboy, Cliente cliente, Cupom cupom,
      Restaurante restaurante, List<Item> itens, SituacaoPedido situacao, String codigoEntrega,
      double valorCobrado, double gorjeta, LocalDate dataEntrega) {
    if (id <= 0 || cliente == null || restaurante == null || endereco == null || situacao == null) {
      throw new IllegalArgumentException("Dados obrigatórios do pedido são inválidos");
    }
    this.id = id;
    if (id > proximoId) {
      proximoId = id;
    }
    this.endereco = endereco;
    this.motoboy = motoboy;
    this.cliente = cliente;
    this.cupom = cupom;
    this.restaurante = restaurante;
    this.itens = itens == null ? new ArrayList<>() : new ArrayList<>(itens);
    this.situacao = situacao;
    this.codigoEntrega = codigoEntrega == null ? "" : codigoEntrega;
    this.valorCobrado = valorCobrado;
    this.gorjeta = Math.max(0.0, gorjeta);
    this.dataEntrega = dataEntrega;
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

  public void avancarPedido(Usuario responsavel) throws LimitePedidosException {
    if (itens.isEmpty()) {
      throw new AvancoStatusNegadoException("Não é permitido avançar o status com a lista de itens vazia");
    }
    if (situacao.getStatus() == StatusPedido.PREENCHENDO_PEDIDO) {
      throw new AvancoStatusNegadoException("Não é permitido enviar o pedido sem pagar, utilize confirmar()");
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
    if (status == StatusPedido.AGUARDANDO_ACEITE && responsavel instanceof Restaurante) {
      restaurante.validarAceitePedido();
    }
    situacao.avancarStatus(responsavel);
    if (situacao.getStatus() == StatusPedido.ENTREGUE && this.dataEntrega == null) {
      this.dataEntrega = LocalDate.now();
    }
  }

  // CLI-04: único jeito de enviar o pedido ao restaurante; o cliente confirma o pedido. Valida tudo antes de mexer no saldo: pedido com itens, restaurante
  // aberto e abaixo do limite, cupom ainda válido e saldo suficiente. Só então envia (AGUARDANDO_ACEITE) e
  // debita o total; se qualquer validação falhar, nem o pedido nem o saldo mudam.
  public void confirmar(Cliente pagante, LocalDate hoje) throws SaldoInsuficienteException,
      RestauranteFechadoException, LimitePedidosException, CupomInvalidoException {
    if (pagante == null || !pagante.equals(cliente)) {
      throw new AvancoStatusNegadoException("Esse pedido pertence a outro cliente");
    }
    if (situacao.getStatus() != StatusPedido.PREENCHENDO_PEDIDO) {
      throw new AvancoStatusNegadoException("Esse pedido já foi confirmado");
    }
    if (itens.isEmpty()) {
      throw new AvancoStatusNegadoException("Adicione ao menos um item antes de confirmar o pedido");
    }
    restaurante.validarRecebimentoPedido();
    if (cupom != null) {
      cupom.aplicar(String.valueOf(restaurante.getId()), BigDecimal.valueOf(getSubtotal()), hoje);
    }
    double total = getTotal();
    if (!cliente.temSaldoPara(total)) {
      throw new SaldoInsuficienteException();
    }
    situacao.avancarStatus(cliente);
    restaurante.registrarPedido(this);
    cliente.debitar(total);
    this.valorCobrado = total;
  }

  // REST-05: o restaurante aceita o pedido aguardando aceite, que passa para EM_PREPARO. Respeita o limite de pedidos em preparo.
  public void aceitarPedido(Restaurante restaurante) throws LimitePedidosException {
    if (!this.restaurante.equals(restaurante)) {
      throw new AvancoStatusNegadoException("Esse usuário não está autorizado a aceitar esse pedido");
    }
    if (situacao.getStatus() != StatusPedido.AGUARDANDO_ACEITE) {
      throw new AvancoStatusNegadoException("Só é possível aceitar um pedido com o status 'Aguardando aceite'");
    }
    avancarPedido(restaurante);
  }

  // REST-05: o pedido recusado vira CANCELADO e o valor cobrado volta ao saldo do cliente.
  // Valida tudo antes de mexer no status e no saldo.
  public void recusarPedido(Restaurante restaurante) throws ValidacaoException {
    if (!this.restaurante.equals(restaurante)) {
      String msg = "Esse usuário não está autorizado a cancelar esse pedido";
      throw new AvancoStatusNegadoException(msg);
    }
    situacao.recusarPedido();
    if (valorCobrado > 0) {
      cliente.adicionarCredito(valorCobrado);
    }
  }

  public double getValorCobrado() {
    return valorCobrado;
  }

  public double getGorjeta() {
    return gorjeta;
  }

  public void registrarGorjeta(double valor) throws ValidacaoException {
    if (situacao.getStatus() != StatusPedido.ENTREGUE) {
      throw new ValidacaoException("A gorjeta só pode ser registrada após o pedido ser entregue.");
    }
    Validador.validarNaoNegativo(valor, "Gorjeta");
    this.gorjeta = Math.round((this.gorjeta + valor) * 100) / 100.0;
  }

  public LocalDate getDataEntrega() {
    return dataEntrega;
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

  // CLI-07: o código de entrega é visível apenas ao cliente do pedido.
  public String getCodigoEntrega(Usuario solicitante) throws AcessoNegadoException {
    if (solicitante == null || !solicitante.equals(cliente)) {
      throw new AcessoNegadoException("O código de entrega é visível apenas ao cliente do pedido.");
    }
    return codigoEntrega;
  }

  // Confere o código informado na entrega sem revelar o código correto
  public boolean confereCodigoEntrega(String codigoInformado) {
    return codigoInformado != null && codigoEntrega.equals(codigoInformado.trim());
  }

  public Cliente getCliente() {
    return cliente;
  }

  public int getId() {
    return id;
  }

  public SituacaoPedido getSituacao() {
    return situacao;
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
