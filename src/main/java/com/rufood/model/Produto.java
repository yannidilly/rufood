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

import java.util.Locale;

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

    // O nome identifica o produto dentro do cardápio (sem diferenciar maiúsculas e minúsculas),
    // assim uma versão editada ou lida do arquivo continua sendo o mesmo produto.
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Produto)) {
            return false;
        }
        return nome.equalsIgnoreCase(((Produto) outro).nome);
    }

    @Override
    public int hashCode() {
        return nome.toLowerCase(Locale.ROOT).hashCode();
    }
}
