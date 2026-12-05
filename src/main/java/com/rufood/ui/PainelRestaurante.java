package com.rufood.ui;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.rufood.model.Restaurante;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.service.CardapioService;
import com.rufood.service.CupomService;

public class PainelRestaurante extends JPanel {
    public PainelRestaurante(Restaurante restaurante) {
        this(restaurante, new CupomService());
    }

    PainelRestaurante(Restaurante restaurante, CupomService cupons) {
        this(restaurante, new CardapioService(new CardapioRepositorio()), cupons);
    }

    PainelRestaurante(Restaurante restaurante, CardapioService cardapio) {
        this(restaurante, cardapio, new CupomService());
    }

    private PainelRestaurante(Restaurante restaurante, CardapioService cardapio, CupomService cupons) {
        super(new BorderLayout());
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cardápio", new PainelCardapioRestaurante(restaurante, cardapio));
        abas.addTab("Funcionamento", new PainelFuncionamentoRestaurante(restaurante));
        abas.addTab("Cupons", new PainelCuponsRestaurante(restaurante, cupons));
        PainelPedidosRestaurante pedidos = new PainelPedidosRestaurante(restaurante);
        abas.addTab("Pedidos", pedidos);
        abas.addChangeListener(evento -> {
            if (abas.getSelectedComponent() == pedidos) {
                pedidos.atualizar();
            }
        });
        add(abas, BorderLayout.CENTER);
    }
}
