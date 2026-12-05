package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.Test;

class PratosDoDiaTest {
    @Test
    void destacaProdutosMarcadosDeQualquerSecaoEAtualizaAoDesmarcar() throws Exception {
        Restaurante restaurante = new Restaurante("Restaurante", "r@example.com", "", new Endereco(1, 2),
                "11222333000181", "Variada", 10, 22, true, 10);
        restaurante.adicionarSecao("Combos");
        restaurante.adicionarSecao("Sobremesas");

        Produto combo = new Produto("Combo", "Sanduíche e suco", 25, true, false);
        Produto bolo = new Produto("Bolo", "Bolo de chocolate", 12, true, true);
        restaurante.adicionarProduto("Combos", combo);
        restaurante.adicionarProduto("Sobremesas", bolo);

        assertEquals(List.of(bolo), restaurante.getPratosDoDia());
        restaurante.definirPratoDoDia("Combos", combo, true);
        assertEquals(List.of("Combo", "Bolo"),
                restaurante.getPratosDoDia().stream().map(Produto::getNome).toList());

        restaurante.definirPratoDoDia("Sobremesas", bolo, false);
        assertEquals(List.of("Combo"),
                restaurante.getPratosDoDia().stream().map(Produto::getNome).toList());
        assertFalse(restaurante.getCardapio().get(1).getProdutos().getFirst().isPratoDoDia());
    }
}
