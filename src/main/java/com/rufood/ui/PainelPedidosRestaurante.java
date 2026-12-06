package com.rufood.ui;

import java.awt.BorderLayout;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.service.PedidosRestauranteService;

class PainelPedidosRestaurante extends JPanel {
    private final Restaurante restaurante;
    private final PedidosRestauranteService servico = new PedidosRestauranteService();
    private final DefaultListModel<String> linhas = new DefaultListModel<>();

    PainelPedidosRestaurante(Restaurante restaurante) {
        super(new BorderLayout());
        this.restaurante = restaurante;
        add(new JScrollPane(new JList<>(linhas)), BorderLayout.CENTER);
        atualizar();
    }

    void atualizar() {
        linhas.clear();
        for (Pedido pedido : servico.listar(restaurante, restaurante.getPedidos())) {
            String cliente = pedido.getCliente() == null ? "Cliente não informado" : pedido.getCliente().getNome();
            linhas.addElement(cliente + " | Itens: " + pedido.getVolume() + " | " + descrever(pedido.getStatus()));
        }
        if (linhas.isEmpty()) {
            linhas.addElement("Nenhum pedido recebido.");
        }
    }

    private String descrever(StatusPedido status) {
        switch (status) {
            case PREENCHENDO_PEDIDO:
                return "Em preenchimento";
            case AGUARDANDO_ACEITE:
                return "Aguardando aceite";
            case EM_PREPARO:
                return "Em preparo";
            case AGUARDANDO_RETIRADA:
                return "Aguardando retirada";
            case EM_ENTREGA:
                return "Em entrega";
            case ENTREGUE:
                return "Entregue";
            case CANCELADO:
                return "Recusado";
            default:
                return status.name();
        }
    }
}
