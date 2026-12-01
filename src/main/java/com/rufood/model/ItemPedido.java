/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.util.ValidadorUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Item pertencente a um Pedido (composição), preservando o preço unitário no momento da compra.
 */
// TODO: Substituir pela implementação real do [Membro responsável / DOM-05] na integração
public class ItemPedido {

    private final ItemCardapio itemCardapio;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    public ItemPedido(ItemCardapio itemCardapio, int quantidade) {
        if (itemCardapio == null) {
            throw new IllegalArgumentException("O item do cardápio não pode ser nulo.");
        }
        if (!itemCardapio.isDisponivel()) {
            throw new IllegalArgumentException(
                    "O item '" + itemCardapio.getNome() + "' está indisponível no cardápio.");
        }
        this.itemCardapio = itemCardapio;
        this.quantidade = ValidadorUtil.validarInteiroPositivo(quantidade, "Quantidade do item");
        this.precoUnitario = itemCardapio.getPreco().setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularSubtotalItem() {
        BigDecimal qtdDecimal = new BigDecimal(Integer.toString(quantidade));
        return precoUnitario.multiply(qtdDecimal).setScale(2, RoundingMode.HALF_UP);
    }

    public ItemCardapio getItemCardapio() {
        return itemCardapio;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ItemPedido outro)) {
            return false;
        }
        return quantidade == outro.quantidade
                && itemCardapio.equals(outro.itemCardapio)
                && precoUnitario.compareTo(outro.precoUnitario) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemCardapio, quantidade, precoUnitario.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return quantidade + "x " + itemCardapio.getNome() + " (R$ " + calcularSubtotalItem() + ")";
    }
}
