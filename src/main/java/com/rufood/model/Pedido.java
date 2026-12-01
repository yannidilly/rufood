/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.exception.CodigoEntregaInvalidoException;
import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.DadosInvalidosException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.TransicaoStatusInvalidaException;
import com.rufood.util.ValidadorUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Entidade central Pedido do RUFood: gerencia composição de itens, cálculo derivado de volume,
 * subtotal, frete, desconto por cupom, débito na confirmação, estorno em recusa, transições
 * estritas de status, código de entrega e avaliação com gorjeta opcional.
 */
// TODO: Substituir pela implementação real do [Membro responsável / DOM-05 e DOM-06] na integração
public class Pedido implements Identificavel {

    private final String id;
    private final Cliente cliente;
    private final Restaurante restaurante;
    private final List<ItemPedido> itens;
    private final Endereco enderecoEntrega;
    private final Cupom cupomAplicado;
    private final BigDecimal descontoAplicado;
    private final String codigoEntrega;
    private final LocalDateTime dataHoraCriacao;

    private StatusPedido status;
    private Motoboy motoboy;
    private BigDecimal gorjeta;
    private boolean avaliado;

    public Pedido(String id, Cliente cliente, Restaurante restaurante,
                  List<ItemPedido> itens, Endereco enderecoEntrega, String codigoEntrega)
            throws DadosInvalidosException, CupomInvalidoException, SaldoInsuficienteException {
        this(id, cliente, restaurante, itens, enderecoEntrega, null, LocalDate.now(), codigoEntrega);
    }

    public Pedido(String id, Cliente cliente, Restaurante restaurante,
                  List<ItemPedido> itens, Endereco enderecoEntrega,
                  Cupom cupom, LocalDate dataReferencia, String codigoEntrega)
            throws DadosInvalidosException, CupomInvalidoException, SaldoInsuficienteException {
        this.id = ValidadorUtil.validarTextoObrigatorio(id, "ID do pedido");
        if (cliente == null) {
            throw new IllegalArgumentException("O cliente do pedido não pode ser nulo.");
        }
        if (restaurante == null) {
            throw new IllegalArgumentException("O restaurante do pedido não pode ser nulo.");
        }
        if (!restaurante.isAberto()) {
            throw new DadosInvalidosException(
                    "O restaurante '" + restaurante.getNome() + "' está fechado para novos pedidos.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("O pedido deve conter ao menos um item.");
        }
        if (enderecoEntrega == null) {
            throw new IllegalArgumentException("O endereço de entrega não pode ser nulo.");
        }
        this.codigoEntrega = ValidadorUtil.validarTextoObrigatorio(codigoEntrega, "Código de entrega");

        List<ItemPedido> copiaItens = new ArrayList<>();
        for (ItemPedido item : itens) {
            if (item == null) {
                throw new IllegalArgumentException("O pedido não pode conter item nulo.");
            }
            copiaItens.add(item);
        }

        this.cliente = cliente;
        this.restaurante = restaurante;
        this.itens = copiaItens;
        this.enderecoEntrega = enderecoEntrega;
        this.cupomAplicado = cupom;

        BigDecimal subtotalCalculado = calcularSubtotal();
        if (cupom != null) {
            this.descontoAplicado = cupom
                    .aplicar(restaurante.getId(), subtotalCalculado, dataReferencia)
                    .setScale(2, RoundingMode.HALF_UP);
        } else {
            this.descontoAplicado = new BigDecimal("0.00");
        }

        BigDecimal totalParaDebito = calcularValorTotal();
        cliente.debitar(totalParaDebito);

        this.status = StatusPedido.AGUARDANDO_ACEITE;
        this.gorjeta = new BigDecimal("0.00");
        this.dataHoraCriacao = LocalDateTime.now();
    }

    public final int calcularVolume() {
        int volumeTotal = 0;
        for (ItemPedido item : itens) {
            volumeTotal += item.getQuantidade();
        }
        return volumeTotal;
    }

    public final BigDecimal calcularSubtotal() {
        BigDecimal soma = new BigDecimal("0.00");
        for (ItemPedido item : itens) {
            soma = soma.add(item.calcularSubtotalItem());
        }
        return soma.setScale(2, RoundingMode.HALF_UP);
    }

    public final BigDecimal calcularFrete() {
        return restaurante.getEndereco().calcularFrete(enderecoEntrega);
    }

    public final BigDecimal getDesconto() {
        return descontoAplicado;
    }

    public final BigDecimal calcularValorTotal() {
        BigDecimal liquidoItens = calcularSubtotal().subtract(descontoAplicado);
        if (liquidoItens.compareTo(BigDecimal.ZERO) < 0) {
            liquidoItens = new BigDecimal("0.00");
        }
        return liquidoItens.add(calcularFrete()).setScale(2, RoundingMode.HALF_UP);
    }

    public void aceitar() throws TransicaoStatusInvalidaException {
        validarTransicao(StatusPedido.EM_PREPARO);
        this.status = StatusPedido.EM_PREPARO;
    }

    public void recusar() throws TransicaoStatusInvalidaException {
        validarTransicao(StatusPedido.RECUSADO);
        this.status = StatusPedido.RECUSADO;
        BigDecimal totalPago = calcularValorTotal();
        if (totalPago.compareTo(BigDecimal.ZERO) > 0) {
            cliente.estornar(totalPago);
        }
    }

    public void iniciarEntrega(Motoboy motoboyDesignado) throws TransicaoStatusInvalidaException {
        if (motoboyDesignado == null) {
            throw new IllegalArgumentException("O motoboy designado para a entrega não pode ser nulo.");
        }
        validarTransicao(StatusPedido.EM_ENTREGA);
        this.motoboy = motoboyDesignado;
        this.status = StatusPedido.EM_ENTREGA;
    }

    public void confirmarEntrega(String codigoInformado)
            throws TransicaoStatusInvalidaException, CodigoEntregaInvalidoException {
        validarTransicao(StatusPedido.ENTREGUE);
        if (codigoInformado == null || !this.codigoEntrega.equals(codigoInformado.trim())) {
            throw new CodigoEntregaInvalidoException(
                    "Código de entrega inválido para encerramento do pedido " + id + ".");
        }
        this.status = StatusPedido.ENTREGUE;
    }

    public void avaliarEntrega(int notaRestaurante, String comentarioRestaurante,
                               int notaMotoboy, String comentarioMotoboy,
                               BigDecimal gorjetaOpcional)
            throws TransicaoStatusInvalidaException, SaldoInsuficienteException {
        if (this.status != StatusPedido.ENTREGUE) {
            throw new TransicaoStatusInvalidaException(
                    "Somente pedidos com status ENTREGUE podem ser avaliados (atual: " + status + ").");
        }
        if (this.avaliado) {
            throw new TransicaoStatusInvalidaException("Este pedido já foi avaliado anteriormente.");
        }

        Avaliacao avaliacaoRestaurante = new Avaliacao(notaRestaurante, comentarioRestaurante);
        Avaliacao avaliacaoMotoboy = new Avaliacao(notaMotoboy, comentarioMotoboy);

        if (gorjetaOpcional != null && gorjetaOpcional.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal valorGorjeta = ValidadorUtil.validarValorPositivo(gorjetaOpcional, "Gorjeta")
                    .setScale(2, RoundingMode.HALF_UP);
            cliente.debitar(valorGorjeta);
            motoboy.receberGorjeta(valorGorjeta);
            this.gorjeta = valorGorjeta;
        }

        restaurante.adicionarAvaliacao(avaliacaoRestaurante);
        motoboy.adicionarAvaliacao(avaliacaoMotoboy);
        this.avaliado = true;
    }

    private void validarTransicao(StatusPedido novoStatus) throws TransicaoStatusInvalidaException {
        if (!this.status.podeTransicionarPara(novoStatus)) {
            throw new TransicaoStatusInvalidaException(
                    "Transição de status inválida: " + this.status + " -> " + novoStatus);
        }
    }

    @Override
    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public Optional<Motoboy> getMotoboy() {
        return Optional.ofNullable(motoboy);
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(new ArrayList<>(itens));
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public Optional<Cupom> getCupomAplicado() {
        return Optional.ofNullable(cupomAplicado);
    }

    public String getCodigoEntrega() {
        return codigoEntrega;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public BigDecimal getGorjeta() {
        return gorjeta;
    }

    public LocalDateTime getDataHoraCriacao() {
        return dataHoraCriacao;
    }

    public boolean isAvaliado() {
        return avaliado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pedido outro)) {
            return false;
        }
        return id.equals(outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Pedido #" + id + " [" + status + "] - Cliente: " + cliente.getNome()
                + " | Restaurante: " + restaurante.getNome()
                + " | Volume: " + calcularVolume()
                + " | Total: R$ " + calcularValorTotal();
    }
}
