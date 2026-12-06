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
package com.rufood.ui;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.repository.CupomRepositorio;
import com.rufood.repository.PedidoRepositorio;
import com.rufood.repository.Repositorio;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.CardapioService;
import com.rufood.service.CupomService;

public class PainelRestaurante extends JPanel {
    public PainelRestaurante(Restaurante restaurante) {
        this(restaurante, new CupomService(), new CupomRepositorio());
    }

    PainelRestaurante(Restaurante restaurante, CupomService cupons) {
        this(restaurante, cupons, new CupomRepositorio());
    }

    PainelRestaurante(Restaurante restaurante, CupomService cupons, CupomRepositorio cupomRepositorio) {
        this(restaurante, new UsuarioRepositorio(), new CardapioRepositorio(), cupons, cupomRepositorio);
    }

    private PainelRestaurante(
            Restaurante restaurante,
            UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio,
            CupomService cupons,
            CupomRepositorio cupomRepositorio) {
        this(
                restaurante,
                new CardapioService(cardapioRepositorio),
                cupons,
                cupomRepositorio,
                criarRepositorioPedidos(usuarioRepositorio, cardapioRepositorio, cupons),
                usuarioRepositorio);
    }

    PainelRestaurante(Restaurante restaurante, CardapioService cardapio) {
        this(restaurante, cardapio, new CupomService(), null, null, null);
    }

    private PainelRestaurante(
            Restaurante restaurante,
            CardapioService cardapio,
            CupomService cupons,
            CupomRepositorio cupomRepositorio,
            Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Usuario> usuarioRepositorio) {
        super(new BorderLayout());
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cardápio", new PainelCardapioRestaurante(restaurante, cardapio));
        abas.addTab("Funcionamento", new PainelFuncionamentoRestaurante(restaurante, usuarioRepositorio));
        abas.addTab("Cupons", new PainelCuponsRestaurante(restaurante, cupons, cupomRepositorio));
        PainelPedidosRestaurante pedidos = new PainelPedidosRestaurante(
                restaurante, pedidoRepositorio, usuarioRepositorio);
        abas.addTab("Pedidos", pedidos);
        abas.addChangeListener(evento -> {
            if (abas.getSelectedComponent() == pedidos) {
                pedidos.atualizar();
            }
        });
        add(abas, BorderLayout.CENTER);
    }

    private static Repositorio<Pedido> criarRepositorioPedidos(
            UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio,
            CupomService cupons) {
        try {
            List<Usuario> usuarios = usuarioRepositorio.listar();
            List<EntradaCardapio> cardapio = cardapioRepositorio.carregar();
            return new PedidoRepositorio(usuarios, cardapio, cupons);
        } catch (PersistenciaException e) {
            System.err.println("Erro ao carregar dados de pedidos do restaurante: " + e.getMessage());
            return null;
        }
    }
}
