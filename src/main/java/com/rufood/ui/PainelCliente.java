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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cliente;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.repository.CupomRepositorio;
import com.rufood.repository.PedidoRepositorio;
import com.rufood.repository.Repositorio;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.AvaliacaoService;
import com.rufood.service.BuscaRestauranteService;
import com.rufood.service.BuscaRestauranteService.FonteRestaurantes;
import com.rufood.service.ClienteService;
import com.rufood.service.ConfirmarPedidoService;
import com.rufood.service.CupomService;
import com.rufood.service.MontarPedidoService;
import com.rufood.service.PedidosClienteService;
import com.rufood.ui.PainelBuscaRestaurantes.CarregadorCardapio;

/** Painel principal da área do cliente (GUI-03). */
public class PainelCliente extends JPanel {

    public PainelCliente(Cliente cliente) {
        this(cliente, new UsuarioRepositorio(), new CardapioRepositorio(),
                new CupomRepositorio(), new AvaliacaoRepositorio());
    }

    private PainelCliente(
            Cliente cliente,
            UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio,
            CupomRepositorio cupomRepositorio,
            AvaliacaoRepositorio avaliacaoRepositorio) {
        this(
                cliente,
                new ClienteService(usuarioRepositorio),
                new BuscaRestauranteService(),
                () -> carregarRestaurantes(usuarioRepositorio, avaliacaoRepositorio),
                restaurante -> cardapioRepositorio.carregarSecoesDoRestaurante(restaurante.getId()),
                carregarDadosSessao(usuarioRepositorio, cardapioRepositorio, cupomRepositorio, avaliacaoRepositorio),
                usuarioRepositorio,
                avaliacaoRepositorio);
    }

    private PainelCliente(
            Cliente cliente,
            ClienteService clienteService,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio,
            ContextoPersistenciaCliente contexto,
            UsuarioRepositorio usuarioRepositorio,
            AvaliacaoRepositorio avaliacaoRepositorio) {
        this(
                cliente,
                clienteService,
                buscaService,
                fonteRestaurantes,
                carregadorCardapio,
                contexto.pedidos,
                new PedidosClienteService(),
                new AvaliacaoService(avaliacaoRepositorio, usuarioRepositorio, contexto.pedidoRepositorio),
                new MontarPedidoService(contexto.cupomService::listarTodos),
                new ConfirmarPedidoService(),
                contexto.pedidoRepositorio,
                usuarioRepositorio);
    }

    public PainelCliente(
            Cliente cliente,
            ClienteService clienteService,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio) {
        this(cliente, clienteService, buscaService, fonteRestaurantes, carregadorCardapio, new ArrayList<>());
    }

    public PainelCliente(
            Cliente cliente,
            ClienteService clienteService,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio,
            List<Pedido> pedidos) {
        this(
                cliente,
                clienteService,
                buscaService,
                fonteRestaurantes,
                carregadorCardapio,
                pedidos,
                new PedidosClienteService(),
                new AvaliacaoService());
    }

    public PainelCliente(
            Cliente cliente,
            ClienteService clienteService,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio,
            List<Pedido> pedidos,
            PedidosClienteService pedidosService,
            AvaliacaoService avaliacaoService) {
        this(
                cliente,
                clienteService,
                buscaService,
                fonteRestaurantes,
                carregadorCardapio,
                pedidos,
                pedidosService,
                avaliacaoService,
                new MontarPedidoService(List::of),
                new ConfirmarPedidoService(),
                null,
                null);
    }

    private PainelCliente(
            Cliente cliente,
            ClienteService clienteService,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio,
            List<Pedido> pedidos,
            PedidosClienteService pedidosService,
            AvaliacaoService avaliacaoService,
            MontarPedidoService montarPedidoService,
            ConfirmarPedidoService confirmarPedidoService,
            Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Usuario> usuarioRepositorio) {
        super(new BorderLayout(8, 8));
        Objects.requireNonNull(cliente, "cliente");
        Objects.requireNonNull(pedidos, "pedidos");
        Objects.requireNonNull(pedidosService, "pedidosService");
        Objects.requireNonNull(avaliacaoService, "avaliacaoService");

        JLabel cabecalho = new JLabel(cliente.descreverPerfil());
        cabecalho.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));
        add(cabecalho, BorderLayout.NORTH);

        PainelSaldoCliente painelSaldo = new PainelSaldoCliente(cliente, clienteService);
        PainelPedidosCliente painelPedidos = new PainelPedidosCliente(cliente, pedidos, pedidosService);
        PainelAvaliacaoCliente painelAvaliacao = new PainelAvaliacaoCliente(
                cliente,
                pedidos,
                avaliacaoService,
                () -> {
                    painelSaldo.atualizarSaldoExibido();
                    painelPedidos.atualizar();
                });
        Runnable aoAtualizarPedidos = () -> {
            painelPedidos.atualizar();
            painelAvaliacao.atualizar();
            painelSaldo.atualizarSaldoExibido();
        };

        JTabbedPane abas = new JTabbedPane();
        abas.addTab(
                "Restaurantes e Cardápio",
                new PainelBuscaRestaurantes(cliente, buscaService, fonteRestaurantes, carregadorCardapio));
        abas.addTab(
                "Novo Pedido",
                new PainelNovoPedidoCliente(
                        cliente,
                        fonteRestaurantes,
                        carregadorCardapio,
                        pedidos,
                        aoAtualizarPedidos,
                        montarPedidoService,
                        confirmarPedidoService,
                        pedidoRepositorio,
                        usuarioRepositorio));
        abas.addTab("Meus Pedidos", painelPedidos);
        abas.addTab("Avaliação", painelAvaliacao);
        abas.addTab("Saldo", painelSaldo);
        add(abas, BorderLayout.CENTER);
    }

    private static final class ContextoPersistenciaCliente {
        private final CupomService cupomService;
        private final Repositorio<Pedido> pedidoRepositorio;
        private final List<Pedido> pedidos;

        private ContextoPersistenciaCliente(
                CupomService cupomService,
                Repositorio<Pedido> pedidoRepositorio,
                List<Pedido> pedidos) {
            this.cupomService = cupomService;
            this.pedidoRepositorio = pedidoRepositorio;
            this.pedidos = pedidos;
        }
    }

    private static ContextoPersistenciaCliente carregarDadosSessao(
            UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio,
            CupomRepositorio cupomRepositorio,
            AvaliacaoRepositorio avaliacaoRepositorio) {
        CupomService cupomService = new CupomService();
        try {
            List<Usuario> usuarios = usuarioRepositorio.listar();
            AvaliacaoRepositorio.vincular(avaliacaoRepositorio.carregar(), usuarios);
            List<EntradaCardapio> cardapio = cardapioRepositorio.carregar();
            cupomService.carregar(cupomRepositorio.carregar());
            PedidoRepositorio pedidoRepositorio = new PedidoRepositorio(usuarios, cardapio, cupomService);
            List<Pedido> pedidos = new ArrayList<>(pedidoRepositorio.listar());
            return new ContextoPersistenciaCliente(cupomService, pedidoRepositorio, pedidos);
        } catch (PersistenciaException e) {
            System.err.println("Erro ao carregar dados do cliente: " + e.getMessage());
            return new ContextoPersistenciaCliente(cupomService, null, new ArrayList<>());
        }
    }

    private static List<Restaurante> carregarRestaurantes(
            UsuarioRepositorio repositorio,
            AvaliacaoRepositorio avaliacaoRepositorio)
            throws PersistenciaException {
        List<Usuario> usuarios = repositorio.listar();
        AvaliacaoRepositorio.vincular(avaliacaoRepositorio.carregar(), usuarios);
        List<Restaurante> restaurantes = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Restaurante) {
                restaurantes.add((Restaurante) usuario);
            }
        }
        return restaurantes;
    }
}
