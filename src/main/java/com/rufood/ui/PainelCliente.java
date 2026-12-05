package com.rufood.ui;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cliente;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.BuscaRestauranteService;
import com.rufood.service.BuscaRestauranteService.FonteRestaurantes;
import com.rufood.service.ClienteService;
import com.rufood.ui.PainelBuscaRestaurantes.CarregadorCardapio;

/** Painel principal da área do cliente com busca/cardápio e gerenciamento de saldo (GUI-03). */
public class PainelCliente extends JPanel {

    public PainelCliente(Cliente cliente) {
        this(cliente, new UsuarioRepositorio(), new CardapioRepositorio());
    }

    private PainelCliente(Cliente cliente, UsuarioRepositorio usuarioRepositorio, CardapioRepositorio cardapioRepositorio) {
        this(
                cliente,
                new ClienteService(usuarioRepositorio),
                new BuscaRestauranteService(),
                () -> carregarRestaurantes(usuarioRepositorio),
                restaurante -> cardapioRepositorio.carregarSecoesDoRestaurante(restaurante.getId()));
    }

    public PainelCliente(
            Cliente cliente,
            ClienteService clienteService,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio) {
        super(new BorderLayout(8, 8));
        Objects.requireNonNull(cliente, "cliente");

        JLabel cabecalho = new JLabel(cliente.descreverPerfil());
        cabecalho.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));
        add(cabecalho, BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab(
                "Restaurantes e Cardápio",
                new PainelBuscaRestaurantes(cliente, buscaService, fonteRestaurantes, carregadorCardapio));
        abas.addTab("Saldo", new PainelSaldoCliente(cliente, clienteService));
        add(abas, BorderLayout.CENTER);
    }

    private static List<Restaurante> carregarRestaurantes(UsuarioRepositorio repositorio)
            throws PersistenciaException {
        List<Restaurante> restaurantes = new ArrayList<>();
        for (Usuario usuario : repositorio.listar()) {
            if (usuario instanceof Restaurante restaurante) {
                restaurantes.add(restaurante);
            }
        }
        return restaurantes;
    }
}
