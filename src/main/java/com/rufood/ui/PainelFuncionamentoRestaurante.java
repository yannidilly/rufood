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

    // Com repositório, a configuração aplicada é gravada em usuarios.csv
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
        formulario.add(new JLabel("Limite de pedidos em preparo"));
        formulario.add(limitePedidos);
        formulario.add(new JLabel("Disponibilidade"));
        formulario.add(aberto);

        JButton aplicar = new JButton("Aplicar");
        aplicar.addActionListener(evento -> aplicarConfiguracao());
        formulario.add(aplicar);
        formulario.add(mensagem);
        add(formulario);
    }

    private void aplicarConfiguracao() {
        String tipoAnterior = restaurante.getTipoComida();
        int aberturaAnterior = restaurante.getHoraAbertura();
        int fechamentoAnterior = restaurante.getHoraFechamento();
        boolean abertoAnterior = restaurante.isAberto();
        int limiteAnterior = restaurante.getLimitePedidos();
        try {
            int novoLimite;
            try {
                novoLimite = Integer.parseInt(limitePedidos.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacaoException("Informe o limite de pedidos como um número inteiro.");
            }
            restaurante.configurarFuncionamento(tipoComida.getText(), TelaCadastro.lerHora(abertura),
                    TelaCadastro.lerHora(fechamento), aberto.isSelected());
            try {
                restaurante.setLimitePedidos(novoLimite);
            } catch (ValidacaoException e) {
                restaurante.configurarFuncionamento(tipoAnterior, aberturaAnterior, fechamentoAnterior,
                        abertoAnterior);
                throw e;
            }
            if (usuarioRepositorio != null) {
                try {
                    usuarioRepositorio.salvar(restaurante);
                } catch (PersistenciaException e) {
                    // desfaz para a memória não divergir do arquivo
                    restaurante.configurarFuncionamento(tipoAnterior, aberturaAnterior, fechamentoAnterior,
                            abertoAnterior);
                    restaurante.setLimitePedidos(limiteAnterior);
                    mensagem.setText("Erro ao salvar: " + e.getMessage());
                    return;
                }
            }
            mensagem.setText("Configuração aplicada.");
        } catch (ValidacaoException e) {
            mensagem.setText(e.getMessage());
        }
    }
}
