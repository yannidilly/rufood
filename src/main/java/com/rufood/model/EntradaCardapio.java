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

import java.util.Objects;

public class EntradaCardapio implements ItemConsultavel {

    private final int restauranteId;
    private final String secao;
    private final Produto produto;

    public EntradaCardapio(int restauranteId, String secao, Produto produto) {
        this.restauranteId = restauranteId;
        this.secao = secao == null ? "" : secao.trim();
        this.produto = Objects.requireNonNull(produto, "produto");
    }

    // ESQUELETO: id da entrada = id do produto.
    public int getId() {
        return produto.getId();
    }

    public int getRestauranteId() {
        return restauranteId;
    }

    public Produto getProduto() {
        return produto;
    }

    @Override
    public String getSecao() {
        return secao;
    }

    @Override
    public String getNome() {
        return produto.getNome();
    }

    @Override
    public String getDescricao() {
        return produto.getDescricao();
    }

    @Override
    public double getPreco() {
        return produto.getPreco();
    }

    @Override
    public boolean isDisponivel() {
        return produto.isDisponivel();
    }

    @Override
    public boolean isPratoDoDia() {
        return produto.isPratoDoDia();
    }

    @Override
    public String toString() {
        return getNome() + " (" + secao + ") - R$ " + String.format("%.2f", getPreco())
                + (isPratoDoDia() ? " [PRATO DO DIA]" : "")
                + (isDisponivel() ? "" : " [INDISPONÍVEL]");
    }
}
