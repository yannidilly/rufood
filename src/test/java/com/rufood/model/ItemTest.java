package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import com.rufood.exception.QuantidadeInvalidaException;
import com.rufood.exception.QuantidadeNegativaException;
import com.rufood.exception.ValidacaoException;

class ItemTest {
    private static final double TOLERANCIA = 0.0001;

    // O preço é simulado via override porque o construtor de Produto recusa preço <= 0
    // e alguns testes usam preço zero.
    private static Produto produtoComPreco(double preco) {
        try {
            return new Produto("Produto", "Produto de teste", 1.0, true, false) {
                @Override
                public double getPreco() {
                    return preco;
                }
            };
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void deveGuardarAQuantidade() {
        Item item = new Item(produtoComPreco(10.0), 3);

        assertEquals(3, item.getQuantidade());
    }

    @Test
    void precoDeUmaUnidadeDeveSerOPrecoDoProduto() {
        Item item = new Item(produtoComPreco(19.90), 1);

        assertEquals(19.90, item.getPreco(), TOLERANCIA);
    }

    @Test
    void deveMultiplicarPrecoDoProdutoPelaQuantidade() {
        Item item = new Item(produtoComPreco(19.90), 3);

        assertEquals(59.70, item.getPreco(), TOLERANCIA);
    }

    @Test
    void precoDeveSerZeroQuandoProdutoForGratuito() {
        Item item = new Item(produtoComPreco(0.0), 4);

        assertEquals(0.0, item.getPreco(), TOLERANCIA);
    }

    @Test
    void deveRecusarQuantidadeNegativa() {
        Produto produto = produtoComPreco(10.0);

        assertThrows(QuantidadeNegativaException.class, () -> new Item(produto, -1));
    }

    @Test
    void deveRecusarQuantidadeZero() {
        Produto produto = produtoComPreco(10.0);

        QuantidadeInvalidaException erro = assertThrows(QuantidadeInvalidaException.class,
                () -> new Item(produto, 0));
        assertEquals("A quantidade do item deve ser maior que zero", erro.getMessage());
    }

    @Test
    void quantidadeNegativaTambemDeveSerUmaQuantidadeInvalida() {
        Produto produto = produtoComPreco(10.0);

        assertThrows(QuantidadeInvalidaException.class, () -> new Item(produto, -1));
    }

    @Test
    void precoUnitarioDeveSerOPrecoDoProdutoIndependenteDaQuantidade() {
        Item item = new Item(produtoComPreco(19.90), 3);

        assertEquals(19.90, item.getPrecoUnitario(), TOLERANCIA);
    }

    // ---------- NÃO TESTADO: depende de outra branch ----------

    @Test
    @Disabled("Depende de DOM-04: Produto ainda não tem construtor nem preço próprio")
    void deveCalcularPrecoComProdutoReal() {
        // criar um Produto com preço pelo construtor (sem simulação) e conferir preço * quantidade
    }
}
