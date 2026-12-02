package com.rufood.model;

import com.rufood.exception.ValidacaoException;

public class Produto {
    private final String nome;
    private final String descricao;
    private final double preco;
    private final boolean disponivel;
    private final boolean pratoDoDia;

    public Produto(String nome, String descricao, double preco, boolean disponivel, boolean pratoDoDia)
            throws ValidacaoException {
        if (nome == null || nome.trim().length() < 2) {
            throw new ValidacaoException("O nome do produto deve ter pelo menos dois caracteres.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new ValidacaoException("Informe a descrição do produto.");
        }
        if (!Double.isFinite(preco) || preco <= 0) {
            throw new ValidacaoException("O preço do produto deve ser positivo e finito.");
        }
        this.nome = nome.trim();
        this.descricao = descricao.trim();
        this.preco = preco;
        this.disponivel = disponivel;
        this.pratoDoDia = pratoDoDia;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getPreco() {
        return preco;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public boolean isPratoDoDia() {
        return pratoDoDia;
    }
}
