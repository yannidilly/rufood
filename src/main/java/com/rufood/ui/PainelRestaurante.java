package com.rufood.ui;

import java.awt.BorderLayout;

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
        for (Secao secao : restaurante.getCardapio()) {
            linhas.addElement(secao.getNome());
            for (Produto produto : secao.getProdutos()) {
                String estado = produto.isDisponivel() ? "disponível" : "indisponível";
                linhas.addElement(String.format("  %s | R$ %.2f | %s", produto.getNome(), produto.getPreco(), estado));
            }
        }
        if (linhas.isEmpty()) {
            linhas.addElement("Nenhuma seção cadastrada.");
        }
        return new JScrollPane(new JList<>(linhas));
    }
}
