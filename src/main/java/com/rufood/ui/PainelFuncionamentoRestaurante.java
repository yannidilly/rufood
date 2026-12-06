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

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;

public class PainelFuncionamentoRestaurante extends JPanel {
    private final Restaurante restaurante;
    private final Repositorio<Usuario> usuarioRepositorio;
    private final JTextField tipoComida;
    private final JTextField abertura;
    private final JTextField fechamento;
    private final JTextField limitePedidos;
    private final JCheckBox aberto;
    private final JLabel mensagem = new JLabel();

    public PainelFuncionamentoRestaurante(Restaurante restaurante) {
        this(restaurante, null);
    }

    public PainelFuncionamentoRestaurante(Restaurante restaurante, Repositorio<Usuario> usuarioRepositorio) {
        super(new GridLayout(0, 2, 8, 8));
        this.restaurante = restaurante;
        this.usuarioRepositorio = usuarioRepositorio;
        tipoComida = new JTextField(restaurante.getTipoComida());
        abertura = new JTextField(String.valueOf(restaurante.getHoraAbertura()));
        fechamento = new JTextField(String.valueOf(restaurante.getHoraFechamento()));
        limitePedidos = new JTextField(String.valueOf(restaurante.getLimitePedidos()));
        aberto = new JCheckBox("Aberto", restaurante.isAberto());

        add(new JLabel("Tipo de comida"));
        add(tipoComida);
        add(new JLabel("Hora de abertura (0 a 23)"));
        add(abertura);
        add(new JLabel("Hora de fechamento (0 a 23)"));
        add(fechamento);
        add(new JLabel("Limite de pedidos simultâneos"));
        add(limitePedidos);
        add(new JLabel("Disponibilidade"));
        add(aberto);

        JButton aplicar = new JButton("Aplicar");
        aplicar.addActionListener(evento -> aplicarConfiguracao());
        add(aplicar);
        add(mensagem);
    }

    private void aplicarConfiguracao() {
        try {
            int horaAbertura = Integer.parseInt(abertura.getText().trim());
            int horaFechamento = Integer.parseInt(fechamento.getText().trim());
            int limite = Integer.parseInt(limitePedidos.getText().trim());
            restaurante.configurarFuncionamento(tipoComida.getText(), horaAbertura, horaFechamento, aberto.isSelected());
            restaurante.setLimitePedidos(limite);
            if (usuarioRepositorio != null) {
                usuarioRepositorio.salvar(restaurante);
            }
            mensagem.setText("Configuração aplicada.");
        } catch (NumberFormatException e) {
            mensagem.setText("Informe as horas e o limite como números inteiros.");
        } catch (ValidacaoException | PersistenciaException e) {
            mensagem.setText(e.getMessage());
        }
    }
}
