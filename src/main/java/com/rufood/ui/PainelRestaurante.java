package com.rufood.ui;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.rufood.model.Restaurante;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.service.CardapioService;

public class PainelRestaurante extends JPanel {
    public PainelRestaurante(Restaurante restaurante) {
        this(restaurante, new CardapioService(new CardapioRepositorio()));
    }

    PainelRestaurante(Restaurante restaurante, CardapioService cardapio) {
        super(new BorderLayout());
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cardápio", new PainelCardapioRestaurante(restaurante, cardapio));
        abas.addTab("Funcionamento", new PainelFuncionamentoRestaurante(restaurante));
        add(abas, BorderLayout.CENTER);
    }
}
