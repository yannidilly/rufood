package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;

class RestauranteTest {

    private static Restaurante restaurante(String nome) {
        try {
            return new Restaurante(nome, nome + "@email.com", "senha", new Endereco(0, 0), "11222333000181",
                    "Caseira", 8, 22, true, 10);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Produto produto(String nome, boolean disponivel) throws ValidacaoException {
        return new Produto(nome, "Produto de teste", 10.0, disponivel, false);
    }

    private final Restaurante bar = restaurante("Bar do João");
    private final Restaurante padaria = restaurante("Padaria da Maria");

    @BeforeEach
    void setUp() throws ValidacaoException {
        bar.adicionarSecao("Pratos");
        padaria.adicionarSecao("Pratos");
    }

    // ---------- vínculo do produto com o restaurante ----------

    @Test
    void produtoDeveFicarVinculadoAoRestauranteAoEntrarNoCardapio() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);

        bar.adicionarProduto("Pratos", coxinha);

        assertSame(bar, coxinha.getRestaurante());
    }

    @Test
    void produtoForaDoCardapioNaoDeveTerRestaurante() throws ValidacaoException {
        assertEquals(null, produto("Coxinha", true).getRestaurante());
    }

    @Test
    void naoDeveAdicionarProdutoQueJaPertenceAOutroRestaurante() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);
        padaria.adicionarProduto("Pratos", coxinha);

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bar.adicionarProduto("Pratos", coxinha));
        assertEquals("Esse produto já pertence ao cardápio de outro restaurante.", erro.getMessage());
        assertSame(padaria, coxinha.getRestaurante());
    }

    @Test
    void restaurantesDiferentesPodemTerProdutosComOMesmoNome() throws ValidacaoException {
        bar.adicionarProduto("Pratos", produto("Coxinha", true));
        padaria.adicionarProduto("Pratos", produto("Coxinha", true));

        assertEquals(1, bar.getCardapio().get(0).getProdutos().size());
        assertEquals(1, padaria.getCardapio().get(0).getProdutos().size());
    }

    @Test
    void naoDeveRepetirNomeDeProdutoNoMesmoCardapio() throws ValidacaoException {
        bar.adicionarSecao("Lanches");
        bar.adicionarProduto("Pratos", produto("Coxinha", true));

        assertThrows(ValidacaoException.class, () -> bar.adicionarProduto("Lanches", produto("COXINHA", true)));
    }

    @Test
    void produtoComONomeDeOutroDoCardapioNaoDeveEstarDisponivel() throws ValidacaoException {
        bar.adicionarProduto("Pratos", produto("Coxinha", true));

        // mesmo nome, mas é outro produto (outro id) e não está no cardápio
        assertFalse(bar.estaDisponivel(produto("Coxinha", true)));
    }

    @Test
    void naoDeveAdicionarProdutoNulo() {
        assertThrows(ValidacaoException.class, () -> bar.adicionarProduto("Pratos", null));
    }

    // ---------- estaDisponivel ----------

    @Test
    void produtoDoCardapioDisponivelDeveEstarDisponivel() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);
        bar.adicionarProduto("Pratos", coxinha);

        assertTrue(bar.estaDisponivel(coxinha));
    }

    @Test
    void produtoIndisponivelNoCardapioNaoDeveEstarDisponivel() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", false);
        bar.adicionarProduto("Pratos", coxinha);

        assertFalse(bar.estaDisponivel(coxinha));
    }

    @Test
    void produtoDeOutroRestauranteNaoDeveEstarDisponivelMesmoComNomeIgual() throws ValidacaoException {
        bar.adicionarProduto("Pratos", produto("Coxinha", true));
        Produto coxinhaDaPadaria = produto("Coxinha", true);
        padaria.adicionarProduto("Pratos", coxinhaDaPadaria);

        assertFalse(bar.estaDisponivel(coxinhaDaPadaria));
    }

    @Test
    void produtoForaDeQualquerCardapioNaoDeveEstarDisponivel() throws ValidacaoException {
        assertFalse(bar.estaDisponivel(produto("Coxinha", true)));
        assertFalse(bar.estaDisponivel(null));
    }

    // ---------- prato do dia e edição mantêm o vínculo com o restaurante ----------

    @Test
    void produtoMarcadoComoPratoDoDiaDeveContinuarDisponivel() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);
        bar.adicionarProduto("Pratos", coxinha);

        bar.definirPratoDoDia("Pratos", coxinha, true);

        Produto doCardapio = bar.getPratosDoDia().getFirst();
        assertEquals(coxinha, doCardapio);
        assertSame(bar, doCardapio.getRestaurante());
        assertTrue(bar.estaDisponivel(coxinha));
    }

    @Test
    void produtoEditadoDeveFicarVinculadoEDisponivel() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);
        bar.adicionarProduto("Pratos", coxinha);
        Produto coxinhaGrande = produto("Coxinha grande", true);

        bar.editarProduto("Pratos", coxinha, coxinhaGrande);

        assertSame(bar, coxinhaGrande.getRestaurante());
        assertTrue(bar.estaDisponivel(coxinhaGrande));
        assertFalse(bar.estaDisponivel(coxinha));
    }

    @Test
    void edicaoPodeManterONomeDoProprioProduto() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);
        bar.adicionarProduto("Pratos", coxinha);
        Produto coxinhaIndisponivel = produto("Coxinha", false);

        bar.editarProduto("Pratos", coxinha, coxinhaIndisponivel);

        assertFalse(bar.estaDisponivel(coxinhaIndisponivel));
        assertSame(bar, coxinhaIndisponivel.getRestaurante());
    }

    @Test
    void edicaoNaoDeveRepetirNomeDeOutroProdutoDoCardapio() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);
        bar.adicionarProduto("Pratos", coxinha);
        bar.adicionarProduto("Pratos", produto("Pastel", true));

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bar.editarProduto("Pratos", coxinha, produto("pastel", true)));
        assertEquals("Já existe um produto com esse nome no cardápio.", erro.getMessage());
    }

    @Test
    void edicaoNaoDeveUsarProdutoDeOutroRestaurante() throws ValidacaoException {
        Produto coxinha = produto("Coxinha", true);
        bar.adicionarProduto("Pratos", coxinha);
        Produto pastelDaPadaria = produto("Pastel", true);
        padaria.adicionarProduto("Pratos", pastelDaPadaria);

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bar.editarProduto("Pratos", coxinha, pastelDaPadaria));
        assertEquals("Esse produto já pertence ao cardápio de outro restaurante.", erro.getMessage());
        assertSame(padaria, pastelDaPadaria.getRestaurante());
    }
}
