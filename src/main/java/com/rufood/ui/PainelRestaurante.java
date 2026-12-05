package com.rufood.ui;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.Secao;

public class PainelRestaurante extends JPanel {
    public PainelRestaurante(Restaurante restaurante) {
        super(new BorderLayout());
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cardápio", criarListaCardapio(restaurante));
        abas.addTab("Funcionamento", new PainelFuncionamentoRestaurante(restaurante));
        add(abas, BorderLayout.CENTER);
    }

    private JScrollPane criarListaCardapio(Restaurante restaurante) {
        DefaultListModel<String> linhas = new DefaultListModel<>();
        List<Produto> pratosDoDia = restaurante.getPratosDoDia();
        if (!pratosDoDia.isEmpty()) {
            linhas.addElement("Pratos do dia");
            for (Produto produto : pratosDoDia) {
                linhas.addElement(descreverProduto(produto));
            }
        }
        for (Secao secao : restaurante.getCardapio()) {
            linhas.addElement(secao.getNome());
            for (Produto produto : secao.getProdutos()) {
                linhas.addElement(descreverProduto(produto));
            }
        }
        if (linhas.isEmpty()) {
            linhas.addElement("Nenhuma seção cadastrada.");
        }
        return new JScrollPane(new JList<>(linhas));
    }

    private String descreverProduto(Produto produto) {
        String estado = produto.isDisponivel() ? "disponível" : "indisponível";
        return String.format("  %s | R$ %.2f | %s", produto.getNome(), produto.getPreco(), estado);
    }
}
