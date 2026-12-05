package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Endereco;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.repository.CardapioRepositorio;

class CardapioServiceTest {
    @TempDir
    Path pasta;

    @Test
    void recarregaCadastroEdicaoERemocaoSemAfetarOutroRestaurante() throws Exception {
        Restaurante primeiro = restaurante(21);
        Restaurante segundo = restaurante(22);
        CardapioService servico = servico();
        primeiro.adicionarSecao("Combos");
        segundo.adicionarSecao("Saladas");
        Produto original = servico.cadastrar(primeiro, "Combos", "Combo", "Descrição", 25, true, false);
        servico.cadastrar(segundo, "Saladas", "Salada", "Descrição", 18, true, false);

        Restaurante reaberto = restaurante(21);
        servico().carregar(reaberto);
        Produto cadastrado = reaberto.getCardapio().getFirst().getProdutos().getFirst();
        assertTrue(reaberto.estaDisponivel(cadastrado));
        servico().editar(reaberto, "Combos", cadastrado, "Combo novo", "Nova descrição", 30, false, true);

        Restaurante editado = restaurante(21);
        servico().carregar(editado);
        Produto produto = editado.getCardapio().getFirst().getProdutos().getFirst();
        assertEquals(original.getId(), produto.getId());
        assertEquals("Combo novo", produto.getNome());
        assertEquals("Nova descrição", produto.getDescricao());
        assertEquals(30.0, produto.getPreco());
        assertFalse(produto.isDisponivel());
        assertTrue(produto.isPratoDoDia());

        servico().remover(editado, "Combos", produto);
        Restaurante removido = restaurante(21);
        servico().carregar(removido);
        assertTrue(removido.getCardapio().isEmpty());
        Restaurante outro = restaurante(22);
        servico().carregar(outro);
        assertEquals("Salada", outro.getCardapio().getFirst().getProdutos().getFirst().getNome());
    }

    @Test
    void preservaCardapioEmMemoriaQuandoGravacaoFalha() throws Exception {
        Restaurante restaurante = restaurante(21);
        restaurante.adicionarSecao("Combos");
        Produto primeiro = servico().cadastrar(restaurante, "Combos", "Primeiro", "Descrição", 25, true, false);
        Produto segundo = servico().cadastrar(restaurante, "Combos", "Segundo", "Descrição", 26, true, false);
        CardapioRepositorio repositorioComFalha = new CardapioRepositorio(arquivo()) {
            @Override
            public void salvarCardapioDoRestaurante(Restaurante restaurante) throws PersistenciaException {
                throw new PersistenciaException("Falha de gravação simulada");
            }
        };
        assertThrows(PersistenciaException.class,
                () -> new CardapioService(repositorioComFalha).remover(restaurante, "Combos", primeiro));
        assertEquals(primeiro, restaurante.getCardapio().getFirst().getProdutos().get(0));
        assertEquals(segundo, restaurante.getCardapio().getFirst().getProdutos().get(1));
    }

    private Path arquivo() {
        return pasta.resolve("cardapio.csv");
    }

    private CardapioService servico() {
        return new CardapioService(new CardapioRepositorio(arquivo()));
    }

    private Restaurante restaurante(int id) throws ValidacaoException {
        return new Restaurante(id, "Restaurante " + id, "r" + id + "@example.com", "",
                new Endereco(1, 2), "11222333000181", "Variada", 10, 22, true, 10);
    }
}
