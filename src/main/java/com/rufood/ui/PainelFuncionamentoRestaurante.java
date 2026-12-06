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
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;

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

public final class PainelFuncionamentoRestaurante extends JPanel {
    private final Restaurante restaurante;
    private final JTextField tipoComida;
    private final JTextField abertura;
    private final JTextField fechamento;
    private final JTextField limitePedidos;
    private final JCheckBox aberto;
    private final Repositorio<Usuario> usuarioRepositorio;
    private final JLabel mensagem = new JLabel();

    public PainelFuncionamentoRestaurante(Restaurante restaurante) {
        this(restaurante, null);
    }

    // Com repositório, as alterações de funcionamento (inclusive o limite de pedidos) são gravadas em arquivo
    public PainelFuncionamentoRestaurante(Restaurante restaurante, Repositorio<Usuario> usuarioRepositorio) {
        super(new GridBagLayout());
        this.usuarioRepositorio = usuarioRepositorio;
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        this.restaurante = restaurante;
        tipoComida = new JTextField(restaurante.getTipoComida(), 18);
        abertura = new JTextField(String.valueOf(restaurante.getHoraAbertura()));
        fechamento = new JTextField(String.valueOf(restaurante.getHoraFechamento()));
        limitePedidos = new JTextField(String.valueOf(restaurante.getLimitePedidos()));
        aberto = new JCheckBox("Aberto", restaurante.isAberto());

        formulario.add(new JLabel("Categoria do restaurante"));
        formulario.add(tipoComida);
        formulario.add(new JLabel("Hora de abertura (0 a 23)"));
        formulario.add(abertura);
        formulario.add(new JLabel("Hora de fechamento (0 a 23)"));
        formulario.add(fechamento);
        formulario.add(new JLabel("Limite de pedidos simultâneos"));
        formulario.add(limitePedidos);
        formulario.add(new JLabel("Disponibilidade"));
        formulario.add(aberto);

        JButton aplicar = new JButton("Aplicar");
        aplicar.addActionListener(evento -> aplicarConfiguracao());
        formulario.add(aplicar);
        formulario.add(mensagem);
        add(formulario);
    }

    private int lerLimite() throws ValidacaoException {
        try {
            return Integer.parseInt(limitePedidos.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Informe o limite de pedidos como número inteiro.");
        }
    }

    private void aplicarConfiguracao() {
        try {
            restaurante.configurarFuncionamento(tipoComida.getText(), TelaCadastro.lerHora(abertura),
                    TelaCadastro.lerHora(fechamento), aberto.isSelected());
            restaurante.setLimitePedidos(lerLimite());
            if (usuarioRepositorio != null) {
                usuarioRepositorio.salvar(restaurante);
            }
            mensagem.setText("Configuração aplicada.");
        } catch (ValidacaoException | PersistenciaException e) {
            mensagem.setText(e.getMessage());
        }
    }
}
