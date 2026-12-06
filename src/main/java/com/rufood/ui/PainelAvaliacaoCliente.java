package com.rufood.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Avaliavel;
import com.rufood.model.Cliente;
import com.rufood.model.Pedido;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;

/** Aba de avaliação de restaurante/motoboy após pedido entregue (GUI-03 / DOM-08). */
public class PainelAvaliacaoCliente extends JPanel {

    private enum TipoAvaliado {
        RESTAURANTE("Restaurante"),
        MOTOBOY("Motoboy");

        private final String rotulo;

        TipoAvaliado(String rotulo) {
            this.rotulo = rotulo;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    private static final class OpcaoPedidoEntregue {
        private final Pedido pedido;

        private OpcaoPedidoEntregue(Pedido pedido) {
            this.pedido = pedido;
        }

        private Pedido getPedido() {
            return pedido;
        }

        @Override
        public String toString() {
            return "Pedido #" + pedido.getId() + " - " + pedido.getRestaurante().getNome();
        }
    }

    private final Cliente cliente;
    private final List<Pedido> pedidos;

    private final JComboBox<OpcaoPedidoEntregue> comboPedidos = new JComboBox<>();
    private final JComboBox<TipoAvaliado> comboAlvo = new JComboBox<>(TipoAvaliado.values());
    private final JComboBox<Integer> comboNota = new JComboBox<>(new Integer[] { 5, 4, 3, 2, 1 });
    private final JTextField campoComentario = new JTextField();
    private final JLabel mensagem = new JLabel(" ");

    public PainelAvaliacaoCliente(Cliente cliente, List<Pedido> pedidos) {
        super(new BorderLayout(8, 8));
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.pedidos = Objects.requireNonNull(pedidos, "pedidos");
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Pedido entregue"));
        formulario.add(comboPedidos);
        formulario.add(new JLabel("Avaliar"));
        formulario.add(comboAlvo);
        formulario.add(new JLabel("Nota (1 a 5)"));
        formulario.add(comboNota);
        formulario.add(new JLabel("Comentário"));
        formulario.add(campoComentario);

        JButton enviar = new JButton("Enviar avaliação");
        enviar.addActionListener(evento -> enviarAvaliacao());
        formulario.add(enviar);
        formulario.add(mensagem);

        add(formulario, BorderLayout.NORTH);
        atualizar();
    }

    /** Atualiza a lista de pedidos entregues elegíveis para avaliação. */
    public final void atualizar() {
        comboPedidos.removeAllItems();
        for (Pedido pedido : pedidos) {
            if (pedido.getStatus() == StatusPedido.ENTREGUE) {
                comboPedidos.addItem(new OpcaoPedidoEntregue(pedido));
            }
        }
        if (comboPedidos.getItemCount() == 0) {
            mensagem.setText("Nenhum pedido entregue disponível para avaliação.");
        } else if ("Nenhum pedido entregue disponível para avaliação.".equals(mensagem.getText())) {
            mensagem.setText(" ");
        }
    }

    private void enviarAvaliacao() {
        OpcaoPedidoEntregue selecionado = (OpcaoPedidoEntregue) comboPedidos.getSelectedItem();
        if (selecionado == null) {
            mensagem.setText("Nenhum pedido entregue selecionado.");
            return;
        }
        Pedido pedido = selecionado.getPedido();
        TipoAvaliado alvoSelecionado = (TipoAvaliado) comboAlvo.getSelectedItem();
        Usuario avaliado = alvoSelecionado == TipoAvaliado.MOTOBOY
                ? pedido.getMotoboy()
                : pedido.getRestaurante();
        if (!(avaliado instanceof Avaliavel avaliavel)) {
            mensagem.setText("Este pedido ainda não possui " + alvoSelecionado.toString().toLowerCase() + " associado.");
            return;
        }
        Integer nota = (Integer) comboNota.getSelectedItem();
        if (nota == null) {
            mensagem.setText("Selecione uma nota.");
            return;
        }
        try {
            Avaliacao avaliacao = new Avaliacao(
                    nota,
                    campoComentario.getText(),
                    pedido.getId(),
                    cliente.getId(),
                    avaliado.getId());
            avaliavel.adicionarAvaliacao(avaliacao);
            campoComentario.setText("");
            mensagem.setText(String.format(
                    "Avaliação registrada! Média atual: %.1f",
                    avaliavel.calcularMediaAvaliacoes()));
        } catch (ValidacaoException e) {
            mensagem.setText(e.getMessage());
        }
    }
}

