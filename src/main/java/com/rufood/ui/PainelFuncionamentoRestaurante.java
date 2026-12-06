package com.rufood.ui;

import java.awt.GridLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;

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
        super(new GridBagLayout());
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        this.restaurante = restaurante;
        tipoComida = new JTextField(restaurante.getTipoComida(), 18);
        abertura = new JTextField(String.valueOf(restaurante.getHoraAbertura()));
        fechamento = new JTextField(String.valueOf(restaurante.getHoraFechamento()));
        aberto = new JCheckBox("Aberto", restaurante.isAberto());

        formulario.add(new JLabel("Categoria do restaurante"));
        formulario.add(tipoComida);
        formulario.add(new JLabel("Hora de abertura (0 a 23)"));
        formulario.add(abertura);
        formulario.add(new JLabel("Hora de fechamento (0 a 23)"));
        formulario.add(fechamento);
        formulario.add(new JLabel("Disponibilidade"));
        formulario.add(aberto);

        JButton aplicar = new JButton("Aplicar");
        aplicar.addActionListener(evento -> aplicarConfiguracao());
        formulario.add(aplicar);
        formulario.add(mensagem);
        add(formulario);
    }

    private void aplicarConfiguracao() {
        try {
            restaurante.configurarFuncionamento(tipoComida.getText(), TelaCadastro.lerHora(abertura),
                    TelaCadastro.lerHora(fechamento), aberto.isSelected());
            mensagem.setText("Configuração aplicada.");

        } catch (ValidacaoException e) {
            mensagem.setText(e.getMessage());
        }
    }
}
