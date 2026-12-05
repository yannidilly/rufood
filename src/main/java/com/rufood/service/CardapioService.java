package com.rufood.service;

import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.Secao;
import com.rufood.repository.CardapioRepositorio;

public class CardapioService {
    private final CardapioRepositorio repositorio;

    public CardapioService(CardapioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public void carregar(Restaurante restaurante) throws PersistenciaException {
        restaurante.substituirCardapio(repositorio.carregarSecoesDoRestaurante(restaurante.getId()));
    }

    public Produto cadastrar(Restaurante restaurante, String secao, String nome, String descricao,
            double preco, boolean disponivel, boolean pratoDoDia) throws ValidacaoException, PersistenciaException {
        synchronized (CardapioRepositorio.class) {
            repositorio.carregar();
            Produto produto = new Produto(nome, descricao, preco, disponivel, pratoDoDia);
            alterar(restaurante, () -> restaurante.adicionarProduto(secao, produto));
            return produto;
        }
    }

    public void editar(Restaurante restaurante, String secao, Produto atual, String nome, String descricao,
            double preco, boolean disponivel, boolean pratoDoDia) throws ValidacaoException, PersistenciaException {
        Produto atualizado = new Produto(atual.getId(), nome, descricao, preco, disponivel, pratoDoDia);
        alterar(restaurante, () -> restaurante.editarProduto(secao, atual, atualizado));
    }

    public void remover(Restaurante restaurante, String secao, Produto produto)
            throws ValidacaoException, PersistenciaException {
        alterar(restaurante, () -> restaurante.removerProduto(secao, produto));
    }

    private void alterar(Restaurante restaurante, Alteracao alteracao)
            throws ValidacaoException, PersistenciaException {
        synchronized (CardapioRepositorio.class) {
            List<Secao> anterior = restaurante.copiarCardapio();
            alteracao.aplicar();
            try {
                repositorio.salvarCardapioDoRestaurante(restaurante);
            } catch (PersistenciaException e) {
                restaurante.substituirCardapio(anterior);
                throw e;
            }
        }
    }

    @FunctionalInterface
    private interface Alteracao {
        void aplicar() throws ValidacaoException;
    }
}
