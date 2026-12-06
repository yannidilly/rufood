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

import com.rufood.model.Item;
import com.rufood.model.Pedido;

/** Aba de consulta de pedidos realizados pelo cliente em memória (GUI-03, aguardando serviços M5/PER-03). */
public class PainelPedidosCliente extends JPanel {

    private static final class ItemListaPedido {
        private final Pedido pedido;

        private ItemListaPedido(Pedido pedido) {
            this.pedido = pedido;
        }

        private Pedido getPedido() {
            return pedido;
        }

        @Override
        public String toString() {
            return String.format(
                    "Pedido #%d | %s | %s | Total: R$ %.2f",
                    pedido.getId(),
                    pedido.getRestaurante().getNome(),
                    pedido.getStatus(),
                    pedido.getTotal());
        }
    }

    private final List<Pedido> pedidos;
    private final DefaultListModel<ItemListaPedido> modeloPedidos = new DefaultListModel<>();
    private final JList<ItemListaPedido> listaPedidos = new JList<>(modeloPedidos);
    private final DefaultListModel<String> modeloDetalhes = new DefaultListModel<>();
    private final JLabel mensagem = new JLabel(" ");

    public PainelPedidosCliente(List<Pedido> pedidos) {
        super(new BorderLayout(8, 8));
        this.pedidos = Objects.requireNonNull(pedidos, "pedidos");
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

    /** Atualiza a lista de pedidos exibida na aba. */
    public final void atualizar() {
        modeloPedidos.clear();
        modeloDetalhes.clear();
        for (Pedido pedido : pedidos) {
            modeloPedidos.addElement(new ItemListaPedido(pedido));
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
        modeloDetalhes.addElement("Restaurante: " + pedido.getRestaurante().getNome());
        if (pedido.getMotoboy() != null) {
            modeloDetalhes.addElement("Motoboy: " + pedido.getMotoboy().getNome());
        }
        modeloDetalhes.addElement(String.format(
                "Subtotal: R$ %.2f | Frete: R$ %.2f | Desconto: R$ %.2f | Total: R$ %.2f",
                pedido.getSubtotal(), pedido.getFrete(), pedido.getDesconto(), pedido.getTotal()));
        modeloDetalhes.addElement("Itens:");
        for (Item item : pedido.getItens()) {
            modeloDetalhes.addElement(String.format(
                    "  %dx %s (R$ %.2f)",
                    item.getQuantidade(),
                    item.getProduto().getNome(),
                    item.getPreco()));
        }
    }
}

