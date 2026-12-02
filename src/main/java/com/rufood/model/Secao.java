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

import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.ValidacaoException;

public class Secao {
    private final String nome;
    private final List<Produto> produtos = new ArrayList<>();

    public Secao(String nome) throws ValidacaoException {
        if (nome == null || nome.trim().length() < 2) {
            throw new ValidacaoException("O nome da seção deve ter pelo menos dois caracteres.");
        }
        this.nome = nome.trim();
    }

    public String getNome() {
        return nome;
    }

    public List<Produto> getProdutos() {
        return new ArrayList<>(produtos);
    }

    void adicionarProduto(Produto produto) throws ValidacaoException {
        if (produto == null) {
            throw new ValidacaoException("Informe um produto para adicionar à seção.");
        }
        produtos.add(produto);
    }
}
