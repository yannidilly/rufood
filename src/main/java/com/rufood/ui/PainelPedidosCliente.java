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
import java.awt.FlowLayout;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;

import com.rufood.exception.AcessoNegadoException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliavel;
import com.rufood.model.Cliente;
import com.rufood.model.Item;
import com.rufood.model.Pedido;
import com.rufood.model.StatusPedido;
import com.rufood.service.CodigoEntregaService;
import com.rufood.service.PedidosClienteService;

/** Aba de acompanhamento de pedidos do cliente sem notificação em tempo real (CLI-06 / CLI-09 / GUI-03). */
public final class PainelPedidosCliente extends JPanel {

    private static final class ItemListaPedido {
        private final Pedido pedido;
        private final boolean aguardaAcao;

        private ItemListaPedido(Pedido pedido, boolean aguardaAcao) {
            this.pedido = pedido;
            this.aguardaAcao = aguardaAcao;
        }

        private Pedido getPedido() {
            return pedido;
        }

        @Override
        public String toString() {
            String prefixo = aguardaAcao ? "[Aguarda ação] " : "";
            String restaurante = Avaliavel.formatarNomeComMedia(
                    pedido.getRestaurante().getNome(), pedido.getRestaurante());
            double total = Math.round(pedido.getTotal() * 100) / 100.0;
            return prefixo + "Pedido #" + pedido.getId() + " | " + restaurante
                    + " | " + pedido.getStatus() + " | Total: R$ " + total;
        }
    }

    private final Cliente cliente;
    private final List<Pedido> pedidos;
    private final PedidosClienteService pedidosService;
    private final CodigoEntregaService codigoEntregaService = new CodigoEntregaService();
    private final DefaultListModel<ItemListaPedido> modeloPedidos = new DefaultListModel<>();
    private final JList<ItemListaPedido> listaPedidos = new JList<>(modeloPedidos);
    private final DefaultListModel<String> modeloDetalhes = new DefaultListModel<>();
    private final JLabel mensagem = new JLabel(" ");

    public PainelPedidosCliente(List<Pedido> pedidos) {
        this(null, pedidos, new PedidosClienteService());
    }

    public PainelPedidosCliente(Cliente cliente, List<Pedido> pedidos, PedidosClienteService pedidosService) {
        super(new BorderLayout(8, 8));
        this.cliente = cliente;
        this.pedidos = Objects.requireNonNull(pedidos, "pedidos");
        this.pedidosService = Objects.requireNonNull(pedidosService, "pedidosService");
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton atualizar = new JButton("Atualizar pedidos");
        atualizar.addActionListener(evento -> atualizar());
        topo.add(new JLabel("Meus pedidos"));
        topo.add(atualizar);

        add(topo, BorderLayout.NORTH);
        add(criarAreaPrincipal(), BorderLayout.CENTER);
        add(mensagem, BorderLayout.SOUTH);

        atualizar();
    }

    private JSplitPane criarAreaPrincipal() {
        listaPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPedidos.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                exibirDetalhesSelecionado();
            }
        });

        JPanel painelEsquerda = new JPanel(new BorderLayout(4, 4));
        painelEsquerda.add(new JLabel("Pedidos"), BorderLayout.NORTH);
        painelEsquerda.add(new JScrollPane(listaPedidos), BorderLayout.CENTER);

        JPanel painelDireita = new JPanel(new BorderLayout(4, 4));
        painelDireita.add(new JLabel("Detalhes do pedido"), BorderLayout.NORTH);
        painelDireita.add(new JScrollPane(new JList<>(modeloDetalhes)), BorderLayout.CENTER);

        JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, painelEsquerda, painelDireita);
        divisao.setResizeWeight(0.5);
        return divisao;
    }

    /** Atualiza a lista de pedidos exibida na aba, priorizando os que aguardam ação. */
    public final void atualizar() {
        modeloPedidos.clear();
        modeloDetalhes.clear();
        try {
            List<Pedido> ordenados = cliente != null
                    ? pedidosService.listar(cliente, pedidos)
                    : pedidos;
            for (Pedido pedido : ordenados) {
                modeloPedidos.addElement(new ItemListaPedido(pedido, pedidosService.aguardaAcaoCliente(pedido)));
            }
        } catch (ValidacaoException e) {
            mensagem.setText(e.getMessage());
            return;
        }
        if (modeloPedidos.isEmpty()) {
            mensagem.setText("Nenhum pedido realizado nesta sessão.");
        } else {
            mensagem.setText(" ");
            listaPedidos.setSelectedIndex(0);
        }
    }

    private void exibirDetalhesSelecionado() {
        modeloDetalhes.clear();
        ItemListaPedido selecionado = listaPedidos.getSelectedValue();
        if (selecionado == null) {
            return;
        }
        Pedido pedido = selecionado.getPedido();
        modeloDetalhes.addElement("Status: " + pedido.getStatus());
        modeloDetalhes.addElement("Restaurante: " + Avaliavel.formatarNomeComMedia(
                pedido.getRestaurante().getNome(), pedido.getRestaurante()));
        if (pedido.getMotoboy() != null) {
            modeloDetalhes.addElement("Motoboy: " + Avaliavel.formatarNomeComMedia(
                    pedido.getMotoboy().getNome(), pedido.getMotoboy()));
        }
        adicionarCodigoEntrega(pedido);
        double subtotal = Math.round(pedido.getSubtotal() * 100) / 100.0;
        double frete = Math.round(pedido.getFrete() * 100) / 100.0;
        double desconto = Math.round(pedido.getDesconto() * 100) / 100.0;
        double total = Math.round(pedido.getTotal() * 100) / 100.0;
        modeloDetalhes.addElement("Subtotal: R$ " + subtotal + " | Frete: R$ " + frete
                + " | Desconto: R$ " + desconto + " | Total: R$ " + total);
        modeloDetalhes.addElement("Itens:");
        for (Item item : pedido.getItens()) {
            double precoItem = Math.round(item.getPreco() * 100) / 100.0;
            modeloDetalhes.addElement("  " + item.getQuantidade() + "x "
                    + item.getProduto().getNome() + " (R$ " + precoItem + ")");
        }
    }

    private void adicionarCodigoEntrega(Pedido pedido) {
        if (cliente == null || pedido.getCliente() == null
                || pedido.getCliente().getId() != cliente.getId()
                || pedido.getStatus() == StatusPedido.PREENCHENDO_PEDIDO
                || pedido.getStatus() == StatusPedido.CANCELADO) {
            return;
        }
        try {
            String codigo = codigoEntregaService.exibirCodigoEntrega(cliente, pedido);
            modeloDetalhes.addElement("Código de entrega: " + codigo);
        } catch (ValidacaoException | AcessoNegadoException e) {
            mensagem.setText(e.getMessage());
        }
    }
}
