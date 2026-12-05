package com.rufood.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

// Retrato do pedido mostrado ao cliente antes de confirmar: itens, valor dos itens, desconto, frete e total.
// É imutável: mudanças no pedido depois de gerado o resumo não alteram o que já foi mostrado.
public final class ResumoPedido {
    private static final Locale BRASIL = Locale.of("pt", "BR");

    public record LinhaResumo(String produto, int quantidade, double precoUnitario, double subtotal) {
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
            texto.append(String.format(BRASIL, "  %dx %s (%s cada) = %s%n", linha.quantidade(), linha.produto(),
                    reais(linha.precoUnitario()), reais(linha.subtotal())));
        }
        texto.append("Valor dos itens: ").append(reais(valorItens)).append('\n');
        texto.append(temCupom() ? "Desconto (" + codigoCupom + "): -" : "Desconto: -")
                .append(reais(desconto)).append('\n');
        texto.append("Frete: ").append(reais(frete)).append('\n');
        texto.append("Total: ").append(reais(total));
        return texto.toString();
    }
}
