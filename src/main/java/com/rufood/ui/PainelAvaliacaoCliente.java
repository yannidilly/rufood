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
import java.awt.GridLayout;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Avaliavel;
import com.rufood.model.Cliente;
import com.rufood.model.Pedido;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.service.AvaliacaoService;

/** Aba de avaliação de restaurante/motoboy após pedido entregue com gorjeta opcional (CLI-08 / CLI-09 / GUI-03). */
public final class PainelAvaliacaoCliente extends JPanel {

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
            return "Pedido #" + pedido.getId() + " - "
                    + Avaliavel.formatarNomeComMedia(pedido.getRestaurante().getNome(), pedido.getRestaurante());
        }
    }

    private final Cliente cliente;
    private final List<Pedido> pedidos;
    private final AvaliacaoService avaliacaoService;
    private final Runnable aoConcluirAvaliacao;

    private final JComboBox<OpcaoPedidoEntregue> comboPedidos = new JComboBox<>();
    private final JComboBox<TipoAvaliado> comboAlvo = new JComboBox<>(TipoAvaliado.values());
    private final JComboBox<Integer> comboNota = new JComboBox<>(new Integer[] { 5, 4, 3, 2, 1 });
    private final JTextField campoComentario = new JTextField();
    private final JTextField campoGorjeta = new JTextField();
    private final JLabel mensagem = new JLabel(" ");

    public PainelAvaliacaoCliente(Cliente cliente, List<Pedido> pedidos) {
        this(cliente, pedidos, new AvaliacaoService(), null);
    }

    public PainelAvaliacaoCliente(
            Cliente cliente,
            List<Pedido> pedidos,
            AvaliacaoService avaliacaoService,
            Runnable aoConcluirAvaliacao) {
        super(new BorderLayout(8, 8));
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.pedidos = Objects.requireNonNull(pedidos, "pedidos");
        this.avaliacaoService = Objects.requireNonNull(avaliacaoService, "avaliacaoService");
        this.aoConcluirAvaliacao = aoConcluirAvaliacao;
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
        formulario.add(new JLabel("Gorjeta ao motoboy (opcional, R$)"));
        formulario.add(campoGorjeta);

        comboAlvo.addActionListener(evento -> atualizarEstadoGorjeta());
        atualizarEstadoGorjeta();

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

    private void atualizarEstadoGorjeta() {
        boolean eMotoboy = comboAlvo.getSelectedItem() == TipoAvaliado.MOTOBOY;
        campoGorjeta.setEnabled(eMotoboy);
        if (!eMotoboy) {
            campoGorjeta.setText("");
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
        if (!(avaliado instanceof Avaliavel)) {
            mensagem.setText("Este pedido ainda não possui " + alvoSelecionado.toString().toLowerCase() + " associado.");
            return;
        }
        Avaliavel avaliavel = (Avaliavel) avaliado;
        Integer nota = (Integer) comboNota.getSelectedItem();
        if (nota == null) {
            mensagem.setText("Selecione uma nota.");
            return;
        }
        try {
            double gorjeta = lerGorjeta();
            Avaliacao avaliacao = avaliacaoService.avaliar(
                    cliente, pedido, avaliavel, nota, campoComentario.getText(), gorjeta);
            campoComentario.setText("");
            campoGorjeta.setText("");
            if (aoConcluirAvaliacao != null) {
                aoConcluirAvaliacao.run();
            }
            double media = Math.round(avaliavel.calcularMediaAvaliacoes() * 10) / 10.0;
            mensagem.setText("Avaliação (" + avaliacao.getNota() + "★) registrada! Média atual: " + media);
        } catch (NumberFormatException e) {
            mensagem.setText("Informe um valor numérico válido para a gorjeta.");
        } catch (ValidacaoException | SaldoInsuficienteException | PersistenciaException e) {
            mensagem.setText(e.getMessage());
        }
    }

    private double lerGorjeta() {
        if (!campoGorjeta.isEnabled()) {
            return 0.0;
        }
        String texto = campoGorjeta.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(texto);
    }
}
