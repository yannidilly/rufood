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

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RufoodException;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.service.PedidosRestauranteService;

// REST-05 / REST-06: o restaurante lista pedidos, aceita (Em preparo), marca como pronto para retirada ou recusa (com devolução ao saldo).
class PainelPedidosRestaurante extends JPanel {
    private final Restaurante restaurante;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final PedidosRestauranteService servico;
    private final DefaultListModel<String> linhas = new DefaultListModel<>();
    // Mesma ordem das linhas exibidas; a posição selecionada indica o pedido alvo das ações
    private final List<Pedido> exibidos = new ArrayList<>();
    private final JList<String> lista = new JList<>(linhas);
    private final JButton botaoAtualizar = new JButton("Atualizar");
    private final JButton botaoAceitar = new JButton("Aceitar");
    private final JButton botaoPronto = new JButton("Pronto para Retirada");
    private final JButton botaoRecusar = new JButton("Recusar");

    PainelPedidosRestaurante(Restaurante restaurante) {
        this(restaurante, null, null);
    }

    PainelPedidosRestaurante(
            Restaurante restaurante,
            Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Usuario> usuarioRepositorio) {
        super(new BorderLayout());
        this.restaurante = restaurante;
        this.pedidoRepositorio = pedidoRepositorio;
        this.servico = new PedidosRestauranteService(pedidoRepositorio, usuarioRepositorio);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                atualizarBotoes();
            }
        });
        botaoAtualizar.addActionListener(evento -> atualizar());
        botaoAceitar.addActionListener(evento -> executar("ACEITAR"));
        botaoPronto.addActionListener(evento -> executar("PRONTO"));
        botaoRecusar.addActionListener(evento -> executar("RECUSAR"));

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.add(botaoAtualizar);
        acoes.add(botaoAceitar);
        acoes.add(botaoPronto);
        acoes.add(botaoRecusar);

        add(new JScrollPane(lista), BorderLayout.CENTER);
        add(acoes, BorderLayout.SOUTH);
        atualizar();
    }

    void atualizar() {
        linhas.clear();
        exibidos.clear();
        List<Pedido> fonte;
        if (pedidoRepositorio != null) {
            try {
                fonte = pedidoRepositorio.listar();
            } catch (PersistenciaException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(), "Erro ao carregar pedidos",
                        JOptionPane.ERROR_MESSAGE);
                fonte = restaurante.getPedidos();
            }
        } else {
            fonte = restaurante.getPedidos();
        }
        for (Pedido pedido : servico.listar(restaurante, fonte)) {
            String cliente = pedido.getCliente() == null ? "Cliente não informado" : pedido.getCliente().getNome();
            linhas.addElement("#" + pedido.getId() + " | " + cliente
                    + " | Itens: " + pedido.getVolume() + " | " + descrever(pedido.getStatus()));
            exibidos.add(pedido);
        }
        if (linhas.isEmpty()) {
            linhas.addElement("Nenhum pedido recebido.");
        }
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        Pedido selecionado = pedidoSelecionado();
        boolean aguardandoAceite = selecionado != null && selecionado.getStatus() == StatusPedido.AGUARDANDO_ACEITE;
        boolean emPreparo = selecionado != null && selecionado.getStatus() == StatusPedido.EM_PREPARO;
        botaoAceitar.setEnabled(aguardandoAceite);
        botaoPronto.setEnabled(emPreparo);
        botaoRecusar.setEnabled(aguardandoAceite);
    }

    private Pedido pedidoSelecionado() {
        int indice = lista.getSelectedIndex();
        return indice >= 0 && indice < exibidos.size() ? exibidos.get(indice) : null;
    }

    private void executar(String acao) {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            return;
        }
        try {
            if ("ACEITAR".equals(acao)) {
                servico.aceitar(restaurante, pedido);
            } else if ("PRONTO".equals(acao)) {
                servico.marcarProntoParaRetirada(restaurante, pedido);
            } else {
                servico.recusar(restaurante, pedido);
            }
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
