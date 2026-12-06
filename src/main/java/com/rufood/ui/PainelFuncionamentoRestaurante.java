package com.rufood.ui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Restaurante;

@SuppressWarnings("serial")
public final class PainelFuncionamentoRestaurante extends JPanel {
    private final Restaurante restaurante;
    private final JTextField tipoComida;
    private final JTextField abertura;
    private final JTextField fechamento;
    private final JCheckBox aberto;
    private final JLabel mensagem = new JLabel();

    public PainelFuncionamentoRestaurante(Restaurante restaurante) {
        super(new GridLayout(0, 2, 8, 8));
        this.restaurante = restaurante;
        tipoComida = new JTextField(restaurante.getTipoComida());
        abertura = new JTextField(String.valueOf(restaurante.getHoraAbertura()));
        fechamento = new JTextField(String.valueOf(restaurante.getHoraFechamento()));
        aberto = new JCheckBox("Aberto", restaurante.isAberto());

        add(new JLabel("Tipo de comida"));
        add(tipoComida);
        add(new JLabel("Hora de abertura (0 a 23)"));
        add(abertura);
        add(new JLabel("Hora de fechamento (0 a 23)"));
        add(fechamento);
        add(new JLabel("Disponibilidade"));
        add(aberto);

        JButton aplicar = new JButton("Aplicar");
        aplicar.addActionListener(evento -> aplicarConfiguracao());
        add(aplicar);
        add(mensagem);
    }

    private void aplicarConfiguracao() {
        try {
            restaurante.configurarFuncionamento(tipoComida.getText(), Integer.parseInt(abertura.getText().trim()),
                    Integer.parseInt(fechamento.getText().trim()), aberto.isSelected());
            mensagem.setText("Configuração aplicada.");
        } catch (NumberFormatException e) {
            mensagem.setText("Informe as horas como números inteiros.");
        } catch (ValidacaoException e) {
            mensagem.setText(e.getMessage());
        }
    }
}
