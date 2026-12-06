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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

// Retrato do pedido mostrado ao cliente antes de confirmar: itens, valor dos itens, desconto, frete e total.
// É imutável: mudanças no pedido depois de gerado o resumo não alteram o que já foi mostrado.
public final class ResumoPedido {
    private static final Locale BRASIL = Locale.of("pt", "BR");

    public static final class LinhaResumo {
        private final String produto;
        private final int quantidade;
        private final double precoUnitario;
        private final double subtotal;

        public LinhaResumo(String produto, int quantidade, double precoUnitario, double subtotal) {
            this.produto = produto;
            this.quantidade = quantidade;
            this.precoUnitario = precoUnitario;
            this.subtotal = subtotal;
        }

        public String getProduto() {
            return produto;
        }

        public int getQuantidade() {
            return quantidade;
        }

        public double getPrecoUnitario() {
            return precoUnitario;
        }

        public double getSubtotal() {
            return subtotal;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof LinhaResumo)) {
                return false;
            }
            LinhaResumo that = (LinhaResumo) o;
            return quantidade == that.quantidade
                    && Double.compare(that.precoUnitario, precoUnitario) == 0
                    && Double.compare(that.subtotal, subtotal) == 0
                    && Objects.equals(produto, that.produto);
        }

        @Override
        public int hashCode() {
            return Objects.hash(produto, quantidade, precoUnitario, subtotal);
        }

        @Override
        public String toString() {
            return "LinhaResumo{produto='" + produto + "', quantidade=" + quantidade
                    + ", precoUnitario=" + precoUnitario + ", subtotal=" + subtotal + '}';
        }
    }

    private final List<LinhaResumo> linhas;
    private final double valorItens;
    private final String codigoCupom;
    private final double desconto;
    private final double frete;
    private final double total;

    private ResumoPedido(List<LinhaResumo> linhas, double valorItens, String codigoCupom, double desconto,
            double frete, double total) {
        this.linhas = Collections.unmodifiableList(new ArrayList<>(linhas));
        this.valorItens = valorItens;
        this.codigoCupom = codigoCupom;
        this.desconto = desconto;
        this.frete = frete;
        this.total = total;
    }

    public static ResumoPedido de(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Informe o pedido");
        }
        List<LinhaResumo> linhas = new ArrayList<>();
        for (Item item : pedido.getItens()) {
            linhas.add(new LinhaResumo(item.getProduto().getNome(), item.getQuantidade(), item.getPrecoUnitario(),
                    item.getPreco()));
        }
        String codigo = pedido.getCupom() == null ? null : pedido.getCupom().getCodigo();
        return new ResumoPedido(linhas, pedido.getSubtotal(), codigo, pedido.getDesconto(), pedido.getFrete(),
                pedido.getTotal());
    }

    public List<LinhaResumo> getLinhas() {
        return linhas;
    }

    public double getValorItens() {
        return valorItens;
    }

    public boolean temCupom() {
        return codigoCupom != null;
    }

    public String getCodigoCupom() {
        return codigoCupom;
    }

    public double getDesconto() {
        return desconto;
    }

    public double getFrete() {
        return frete;
    }

    public double getTotal() {
        return total;
    }

    private static String reais(double valor) {
        return String.format(BRASIL, "R$ %.2f", valor);
    }

    @Override
    public String toString() {
        StringBuilder texto = new StringBuilder("Itens:\n");
        for (LinhaResumo linha : linhas) {
            texto.append(String.format(BRASIL, "  %dx %s (%s cada) = %s%n", linha.getQuantidade(), linha.getProduto(),
                    reais(linha.getPrecoUnitario()), reais(linha.getSubtotal())));
        }
        texto.append("Valor dos itens: ").append(reais(valorItens)).append('\n');
        texto.append(temCupom() ? "Desconto (" + codigoCupom + "): -" : "Desconto: -")
                .append(reais(desconto)).append('\n');
        texto.append("Frete: ").append(reais(frete)).append('\n');
        texto.append("Total: ").append(reais(total));
        return texto.toString();
    }
}
