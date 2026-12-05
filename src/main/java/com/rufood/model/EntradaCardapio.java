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

    //Identificador da entrada: o do produto, que é único no sistema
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
}