package com.rufood.ui;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.repository.Repositorio;
import com.rufood.service.CardapioService;
import com.rufood.service.CupomService;
import com.rufood.service.PedidosRestauranteService;

public final class PainelRestaurante extends JPanel {
    public PainelRestaurante(Restaurante restaurante) {
        this(restaurante, new CupomService());
    }

    PainelRestaurante(Restaurante restaurante, CupomService cupons) {
        this(restaurante, new CardapioService(new CardapioRepositorio()), cupons);
    }

    // Os pedidos aceitos ou recusados pelo restaurante, e o estorno ao cliente, são gravados nos repositórios informados
    PainelRestaurante(Restaurante restaurante, CupomService cupons, Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Usuario> usuarioRepositorio) {
        this(restaurante, new CardapioService(new CardapioRepositorio()), cupons,
                new PedidosRestauranteService(pedidoRepositorio, usuarioRepositorio), usuarioRepositorio);
    }

    PainelRestaurante(Restaurante restaurante, CardapioService cardapio) {
        this(restaurante, cardapio, new CupomService());
    }

    private PainelRestaurante(Restaurante restaurante, CardapioService cardapio, CupomService cupons) {
        this(restaurante, cardapio, cupons, new PedidosRestauranteService(), null);
    }

    private PainelRestaurante(Restaurante restaurante, CardapioService cardapio, CupomService cupons,
            PedidosRestauranteService pedidosService, Repositorio<Usuario> usuarioRepositorio) {
        super(new BorderLayout());
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cardápio", new PainelCardapioRestaurante(restaurante, cardapio));
        abas.addTab("Funcionamento", new PainelFuncionamentoRestaurante(restaurante, usuarioRepositorio));
        abas.addTab("Cupons", new PainelCuponsRestaurante(restaurante, cupons));
        PainelPedidosRestaurante pedidos = new PainelPedidosRestaurante(restaurante, pedidosService);
        abas.addTab("Pedidos", pedidos);
        abas.addChangeListener(evento -> {
            if (abas.getSelectedComponent() == pedidos) {
                pedidos.atualizar();
            }
        });
        add(abas, BorderLayout.CENTER);
    }
}
