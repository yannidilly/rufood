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

    // Cadastro novo: o id é gerado automaticamente.
    public Produto(String nome, String descricao, double preco, boolean disponivel, boolean pratoDoDia)
            throws ValidacaoException {
        this(proximoId + 1, nome, descricao, preco, disponivel, pratoDoDia);
    }

    // Restauração a partir do arquivo: mantém o id gravado e garante que os próximos
    // produtos cadastrados recebam ids ainda não usados.
    public Produto(int id, String nome, String descricao, double preco, boolean disponivel,
            boolean pratoDoDia) throws ValidacaoException {
        if (nome == null || nome.trim().length() < 2) {
            throw new ValidacaoException("O nome do produto deve ter pelo menos dois caracteres.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new ValidacaoException("Informe a descrição do produto.");
        }
        if (!Double.isFinite(preco) || preco <= 0) {
            throw new ValidacaoException("O preço do produto deve ser positivo e finito.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.descricao = descricao.trim();
        this.preco = preco;
        this.disponivel = disponivel;
        this.pratoDoDia = pratoDoDia;
        if (id > proximoId) {
            proximoId = id;
        }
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
}
