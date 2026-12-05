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

import com.rufood.exception.ValidacaoException;

public class Produto {
    private static int proximoId;

    private final int id;
    private final String nome;
    private final String descricao;
    private final double preco;
    private final boolean disponivel;
    private final boolean pratoDoDia;
    // restaurante dono do produto: definido quando o produto entra no cardápio (Restaurante.adicionarProduto)
    private Restaurante restaurante;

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
        proximoId++;
        this.id = proximoId;
        this.nome = nome.trim();
        this.descricao = descricao.trim();
        this.preco = preco;
        this.disponivel = disponivel;
        this.pratoDoDia = pratoDoDia;
    }

    // ESQUELETO: construtor com id explícito (usado ao carregar do arquivo).
    // Ignora o id recebido por enquanto; a implementação real virá em outra branch.
    public Produto(int id, String nome, String descricao, double preco, boolean disponivel, boolean pratoDoDia)
            throws ValidacaoException {
        this(nome, descricao, preco, disponivel, pratoDoDia);
    }

    // cópia com outro valor de prato do dia: mantém o id e o restaurante, pois continua sendo o mesmo produto
    private Produto(Produto origem, boolean pratoDoDia) {
        this.id = origem.id;
        this.nome = origem.nome;
        this.descricao = origem.descricao;
        this.preco = origem.preco;
        this.disponivel = origem.disponivel;
        this.pratoDoDia = pratoDoDia;
        this.restaurante = origem.restaurante;
    }

    Produto comPratoDoDia(boolean pratoDoDia) {
        return new Produto(this, pratoDoDia);
    }

    public int getId() {
        return id;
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

    public Restaurante getRestaurante() {
        return restaurante;
    }

    // package-private: só o Restaurante vincula o produto, ao cadastrá-lo no cardápio
    void vincularRestaurante(Restaurante restaurante) {
        this.restaurante = restaurante;
    }

    // O id identifica o produto: dois produtos com o mesmo nome continuam sendo produtos diferentes.
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Produto)) {
            return false;
        }
        return id == ((Produto) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
