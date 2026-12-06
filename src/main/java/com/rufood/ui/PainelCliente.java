package com.rufood.ui;

import java.awt.BorderLayout;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cliente;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.CardapioRepositorio;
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
public final class PainelCliente extends JPanel {

    public PainelCliente(Cliente cliente) {
        this(cliente, null);
    }

    // Os pedidos confirmados pelo cliente são gravados no repositório informado (pode ser nulo)
    public PainelCliente(Cliente cliente, Repositorio<Pedido> pedidoRepositorio) {
        this(cliente, pedidoRepositorio, null);
    }

    // "usuarios" é a lista viva da sessão: os restaurantes dela são os mesmos objetos usados pelos pedidos.
    // Sem ela, os restaurantes são lidos do arquivo de usuários.
    public PainelCliente(Cliente cliente, Repositorio<Pedido> pedidoRepositorio,
            Collection<? extends Usuario> usuarios) {
        this(cliente, pedidoRepositorio, usuarios, new CupomService());
    }

    // "cupons" é o serviço compartilhado da sessão: é de onde "Aplicar cupom" busca os cupons dos restaurantes
    public PainelCliente(Cliente cliente, Repositorio<Pedido> pedidoRepositorio,
            Collection<? extends Usuario> usuarios, CupomService cupons) {
        this(cliente, new UsuarioRepositorio(), new CardapioRepositorio(), new AvaliacaoRepositorio(),
                pedidoRepositorio, usuarios, cupons);
    }

    private PainelCliente(
            Cliente cliente,
            UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio,
            AvaliacaoRepositorio avaliacaoRepositorio,
            Repositorio<Pedido> pedidoRepositorio,
            Collection<? extends Usuario> usuarios,
            CupomService cupons) {
        this(
                cliente,
                new ClienteService(usuarioRepositorio),
                new BuscaRestauranteService(),
                () -> carregarRestaurantes(usuarios, usuarioRepositorio),
                restaurante -> {
                    // Vincula os produtos ao restaurante, senão Pedido.addItem os considera indisponíveis
                    restaurante.substituirCardapio(cardapioRepositorio.carregarSecoesDoRestaurante(restaurante.getId()));
                    return new ArrayList<>(restaurante.getCardapio());
                },
                carregarPedidos(cliente, pedidoRepositorio),
                new PedidosClienteService(),
                new AvaliacaoService(avaliacaoRepositorio, usuarioRepositorio),
                new MontarPedidoService(cupons::listarTodos),
                new ConfirmarPedidoService(Clock.systemDefaultZone(), pedidoRepositorio, usuarioRepositorio));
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
                new ConfirmarPedidoService());
    }

    public PainelCliente(
            Cliente cliente,
            ClienteService clienteService,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio,
            List<Pedido> pedidos,
            PedidosClienteService pedidosService,
            AvaliacaoService avaliacaoService,
            MontarPedidoService montarService,
            ConfirmarPedidoService confirmarService) {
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
                        cliente, fonteRestaurantes, carregadorCardapio, pedidos, aoAtualizarPedidos,
                        montarService, confirmarService));
        abas.addTab("Meus Pedidos", painelPedidos);
        abas.addTab("Avaliação", painelAvaliacao);
        abas.addTab("Saldo", painelSaldo);
        add(abas, BorderLayout.CENTER);
    }

    // Pedidos já confirmados por este cliente (e gravados), para a lista "Meus Pedidos" não começar vazia
    private static List<Pedido> carregarPedidos(Cliente cliente, Repositorio<Pedido> repositorio) {
        List<Pedido> pedidos = new ArrayList<>();
        if (repositorio == null) {
            return pedidos;
        }
        try {
            for (Pedido pedido : repositorio.listar()) {
                if (cliente.equals(pedido.getCliente())) {
                    pedidos.add(pedido);
                }
            }
        } catch (PersistenciaException e) {
            System.err.println("Erro ao carregar os pedidos do cliente: " + e.getMessage());
        }
        return pedidos;
    }

    private static List<Restaurante> carregarRestaurantes(Collection<? extends Usuario> usuariosDaSessao,
            UsuarioRepositorio repositorio) throws PersistenciaException {
        List<Restaurante> restaurantes = new ArrayList<>();
        Collection<? extends Usuario> origem = (usuariosDaSessao != null) ? usuariosDaSessao : repositorio.listar();
        for (Usuario usuario : origem) {
            if (usuario instanceof Restaurante restaurante) {
                restaurantes.add(restaurante);
            }
        }
        return restaurantes;
    }
}
