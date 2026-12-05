package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;

class CrudCardapioTest {
    @Test
    void cadastraEditaERemoveProdutoDaSecao() throws Exception {
        Restaurante restaurante = new Restaurante("Restaurante", "r@example.com", "", new Endereco(1, 2),
                "11222333000181", "Variada", 10, 22, true, 10);
        restaurante.adicionarSecao("Combos");
        Produto original = new Produto("Combo", "Sanduíche e suco", 25, true, false);
        restaurante.adicionarProduto("Combos", original);

        Produto alterado = new Produto("Combo vegetariano", "Sanduíche sem carne e suco", 29, false, false);
        restaurante.editarProduto("Combos", original, alterado);
        Produto consultado = restaurante.getCardapio().getFirst().getProdutos().getFirst();
        assertEquals("Combo vegetariano", consultado.getNome());
        assertEquals("Sanduíche sem carne e suco", consultado.getDescricao());
        assertEquals(29.0, consultado.getPreco());
        assertFalse(consultado.isDisponivel());

        assertThrows(ValidacaoException.class, () -> new Produto("Combo", "Descrição", 0, true, false));
        restaurante.removerProduto("Combos", consultado);
        assertTrue(restaurante.getCardapio().getFirst().getProdutos().isEmpty());
    }
}
