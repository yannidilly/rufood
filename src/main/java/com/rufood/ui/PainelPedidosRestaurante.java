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
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import com.rufood.exception.RufoodException;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.service.PedidosRestauranteService;

// REST-05: o restaurante aceita (Em preparo) ou recusa (Recusado, com devolução ao saldo do cliente) pedidos aguardando aceite.
final class PainelPedidosRestaurante extends JPanel {
    private final Restaurante restaurante;
    private final PedidosRestauranteService servico;
    private final DefaultListModel<String> linhas = new DefaultListModel<>();
    // Mesma ordem das linhas exibidas; a posição selecionada indica o pedido alvo das ações
    private final List<Pedido> exibidos = new ArrayList<>();
    private final JList<String> lista = new JList<>(linhas);
    private final JButton botaoAceitar = new JButton("Aceitar");
    private final JButton botaoRecusar = new JButton("Recusar");
    private final JButton botaoPronto = new JButton("Marcar como pronto");

    // Ação do restaurante sobre o pedido selecionado
    @FunctionalInterface
    private interface AcaoSobrePedido {
        void executar(Pedido pedido) throws RufoodException;
    }

    PainelPedidosRestaurante(Restaurante restaurante) {
        this(restaurante, new PedidosRestauranteService());
    }

    PainelPedidosRestaurante(Restaurante restaurante, PedidosRestauranteService servico) {
        super(new BorderLayout());
        this.restaurante = restaurante;
        this.servico = servico;
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                atualizarBotoes();
            }
        });
        botaoAceitar.addActionListener(evento -> executar(pedido -> servico.aceitar(this.restaurante, pedido)));
        botaoRecusar.addActionListener(evento -> executar(pedido -> servico.recusar(this.restaurante, pedido)));
        botaoPronto.addActionListener(evento -> executar(pedido -> servico.marcarPronto(this.restaurante, pedido)));

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.add(botaoAceitar);
        acoes.add(botaoRecusar);
        acoes.add(botaoPronto);

        add(new JScrollPane(lista), BorderLayout.CENTER);
        add(acoes, BorderLayout.SOUTH);
        atualizar();
    }

    void atualizar() {
        linhas.clear();
        exibidos.clear();
        List<Pedido> pedidos;
        try {
            pedidos = servico.listar(restaurante);
        } catch (RufoodException erro) {
            linhas.addElement("Não foi possível carregar os pedidos: " + erro.getMessage());
            atualizarBotoes();
            return;
        }
        for (Pedido pedido : pedidos) {
            String cliente = pedido.getCliente() == null ? "Cliente não informado" : pedido.getCliente().getNome();
            linhas.addElement(cliente + " | Itens: " + pedido.getVolume() + " | " + descrever(pedido.getStatus()));
            exibidos.add(pedido);
        }
        if (linhas.isEmpty()) {
            linhas.addElement("Nenhum pedido pendente.");
        }
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        Pedido selecionado = pedidoSelecionado();
        boolean aguardandoAceite = selecionado != null && selecionado.getStatus() == StatusPedido.AGUARDANDO_ACEITE;
        botaoAceitar.setEnabled(aguardandoAceite);
        botaoRecusar.setEnabled(aguardandoAceite);
        botaoPronto.setEnabled(selecionado != null && selecionado.getStatus() == StatusPedido.EM_PREPARO);
    }

    private Pedido pedidoSelecionado() {
        int indice = lista.getSelectedIndex();
        return indice >= 0 && indice < exibidos.size() ? exibidos.get(indice) : null;
    }

    private void executar(AcaoSobrePedido acao) {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            return;
        }
        try {
            acao.executar(pedido);
        } catch (RufoodException | RuntimeException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível atualizar o pedido",
                    JOptionPane.WARNING_MESSAGE);
        }
        atualizar();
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
