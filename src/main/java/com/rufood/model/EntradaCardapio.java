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
import com.rufood.util.Validador;

public class EntradaCardapio implements ItemConsultavel {

    private final int restauranteId;
    private final Secao secao;
    private final Produto produto;

    public EntradaCardapio(int restauranteId, Secao secao, Produto produto) throws ValidacaoException {
        Validador.validarPositivo(restauranteId, "ID do restaurante");
        if (secao == null) {
            throw new ValidacaoException("A seção do cardápio é obrigatória.");
        }
        if (produto == null) {
            throw new ValidacaoException("O produto da entrada do cardápio é obrigatório.");
        }
        this.restauranteId = restauranteId;
        this.secao = secao;
        this.produto = produto;
    }

    public EntradaCardapio(int restauranteId, String nomeSecao, Produto produto) throws ValidacaoException {
        this(restauranteId, new Secao(nomeSecao), produto);
    }

    // Identificador da entrada: o do produto, que é único no sistema
    public int getId() {
        return produto.getId();
    }

    public int getRestauranteId() {
        return restauranteId;
    }

    public Produto getProduto() {
        return produto;
    }

    @Override
    public Secao getSecao() {
        return secao;
    }

    @Override
    public String getNomeSecao() {
        return secao.getNome();
    }

    /**
     * Garante que o produto desta entrada esteja presente na lista de produtos de sua {@link Secao}.
     */
    public void registrarProdutoNaSecao() throws ValidacaoException {
        if (!secao.getProdutos().contains(produto)) {
            secao.adicionarProduto(produto);
        }
    }

    @Override
    public String getNome() {
        return produto.getNome();
    }

    @Override
    public String getDescricao() {
        return produto.getDescricao();
    }

    @Override
    public double getPreco() {
        return produto.getPreco();
    }

    @Override
    public boolean isDisponivel() {
        return produto.isDisponivel();
    }

    @Override
    public boolean isPratoDoDia() {
        return produto.isPratoDoDia();
    }

    @Override
    public String toString() {
        return getNome() + " (" + secao.getNome() + ") - R$ " + String.format("%.2f", getPreco())
                + (isPratoDoDia() ? " [PRATO DO DIA]" : "")
                + (isDisponivel() ? "" : " [INDISPONÍVEL]");
    }
}
