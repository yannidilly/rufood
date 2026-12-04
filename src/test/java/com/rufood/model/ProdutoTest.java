package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;

class ProdutoTest {

    private static Produto produto(String nome) throws ValidacaoException {
        return new Produto(nome, "Produto de teste", 10.0, true, false);
    }

    @Test
    void cadaProdutoDeveReceberUmIdDiferente() throws ValidacaoException {
        Produto primeiro = produto("Coxinha");
        Produto segundo = produto("Pastel");

        assertNotEquals(primeiro.getId(), segundo.getId());
        assertTrue(segundo.getId() > primeiro.getId());
    }

    @Test
    void produtosComOMesmoNomeNaoDevemSerIguais() throws ValidacaoException {
        Produto coxinha = produto("Coxinha");
        Produto outraCoxinha = produto("Coxinha");

        assertNotEquals(coxinha, outraCoxinha);
    }

    @Test
    void produtoDeveSerIgualASiMesmo() throws ValidacaoException {
        Produto coxinha = produto("Coxinha");

        assertEquals(coxinha, coxinha);
        assertEquals(coxinha.hashCode(), coxinha.hashCode());
    }

    @Test
    void produtoNaoDeveSerIgualANuloNemAOutroTipo() throws ValidacaoException {
        Produto coxinha = produto("Coxinha");

        assertNotEquals(null, coxinha);
        assertNotEquals("Coxinha", coxinha);
    }
}
