package com.rufood.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.service.ClienteService;

/** Aba de consulta e adição de crédito do cliente (CLI-05 / GUI-03). */
@SuppressWarnings("serial")
public final class PainelSaldoCliente extends JPanel {

    private final Cliente cliente;
    private final ClienteService clienteService;
    private final JLabel labelSaldo = new JLabel();
    private final JTextField campoValor = new JTextField();
    private final JLabel mensagem = new JLabel();

    public PainelSaldoCliente(Cliente cliente, ClienteService clienteService) {
        super(new BorderLayout(8, 8));
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.clienteService = Objects.requireNonNull(clienteService, "clienteService");
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Saldo atual"));
        formulario.add(labelSaldo);
        formulario.add(new JLabel("Valor para adicionar (R$)"));
        formulario.add(campoValor);

        JButton adicionar = new JButton("Adicionar crédito");
        adicionar.addActionListener(evento -> adicionarCredito());
        formulario.add(adicionar);
        formulario.add(mensagem);

        add(formulario, BorderLayout.NORTH);
        atualizarSaldoExibido();
    }

    /** Atualiza o saldo exibido com o valor atual do cliente. */
    public final void atualizarSaldoExibido() {
        try {
            double saldo = clienteService.consultarSaldo(cliente);
            double saldoArredondado = Math.round(saldo * 100) / 100.0;
            labelSaldo.setText("R$ " + saldoArredondado);
        } catch (ValidacaoException e) {
            labelSaldo.setText("Indisponível");
            mensagem.setText(e.getMessage());
        }
    }

    private void adicionarCredito() {
        try {
            String texto = campoValor.getText().trim().replace(',', '.');
            double valor = Double.parseDouble(texto);
            clienteService.adicionarCredito(cliente, valor);
            atualizarSaldoExibido();
            campoValor.setText("");
            mensagem.setText("Crédito adicionado com sucesso.");
        } catch (NumberFormatException e) {
            mensagem.setText("Informe um valor numérico válido.");
        } catch (ValidacaoException | PersistenciaException e) {
            mensagem.setText(e.getMessage());
        }
    }
}
