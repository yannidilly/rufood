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

    void editarProduto(Produto produtoAtual, Produto produtoAtualizado) throws ValidacaoException {
        if (produtoAtualizado == null) {
            throw new ValidacaoException("Informe os novos dados do produto.");
        }
        int indice = produtos.indexOf(produtoAtual);
        if (indice < 0) {
            throw new ValidacaoException("O produto selecionado não existe nesta seção.");
        }
        produtos.set(indice, produtoAtualizado);
    }

    void removerProduto(Produto produto) throws ValidacaoException {
        if (!produtos.remove(produto)) {
            throw new ValidacaoException("O produto selecionado não existe nesta seção.");
        }
    }
}
