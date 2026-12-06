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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cupom;
import com.rufood.model.Restaurante;
import com.rufood.repository.CupomRepositorio;
import com.rufood.service.CupomService;

public final class PainelCuponsRestaurante extends JPanel {
    private final CupomService cupomService;
    private final CupomRepositorio cupomRepositorio;
    private final String restauranteId;
    private final JTextField codigo = new JTextField();
    private final JTextField validade = new JTextField();
    private final JTextField valor = new JTextField();
    private final JComboBox<String> tipo = new JComboBox<>(new String[]{"Fixo (R$)", "Percentual (%)"});
    private final JLabel mensagem = new JLabel();
    private static final DateTimeFormatter FORMATO_VALIDADE = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final DefaultListModel<String> cupons = new DefaultListModel<>();

    public PainelCuponsRestaurante(Restaurante restaurante, CupomService cupomService) {
        this(restaurante, cupomService, null);
    }

    public PainelCuponsRestaurante(Restaurante restaurante, CupomService cupomService,
            CupomRepositorio cupomRepositorio) {
        super(new BorderLayout(8, 8));
        this.restauranteId = String.valueOf(restaurante.getId());
        this.cupomService = cupomService;
        this.cupomRepositorio = cupomRepositorio;

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Código"));
        formulario.add(codigo);
        formulario.add(new JLabel("Validade (DD/MM/AAAA)"));
        formulario.add(validade);
        formulario.add(new JLabel("Tipo de desconto"));
        formulario.add(tipo);
        formulario.add(new JLabel("Valor"));
        formulario.add(valor);

        JButton criar = new JButton("Criar cupom");
        criar.addActionListener(evento -> criarCupom());
        formulario.add(criar);
        formulario.add(mensagem);
        add(formulario, BorderLayout.NORTH);
        add(new JScrollPane(new JList<>(cupons)), BorderLayout.CENTER);
        atualizarCupons();
    }

    private void criarCupom() {
        try {
            LocalDate data = LocalDate.parse(validade.getText().trim(), FORMATO_VALIDADE);
            BigDecimal desconto = new BigDecimal(valor.getText().trim().replace(',', '.'));
            if (tipo.getSelectedIndex() == 0) {
                cupomService.criarCupomFixo(restauranteId, codigo.getText(), data, desconto);
            } else {
                cupomService.criarCupomPercentual(restauranteId, codigo.getText(), data, desconto);
            }
            if (cupomRepositorio != null) {
                cupomRepositorio.salvarTodos(cupomService.listarTodos());
            }
            atualizarCupons();
            codigo.setText("");
            valor.setText("");
            mensagem.setText("Cupom criado.");
        } catch (DateTimeParseException e) {
            mensagem.setText("Informe uma data válida no formato DD/MM/AAAA.");
        } catch (NumberFormatException e) {
            mensagem.setText("Informe um desconto numérico.");
        } catch (CupomInvalidoException | PersistenciaException e) {
            mensagem.setText(e.getMessage());
        }
    }

    private void atualizarCupons() {
        cupons.clear();
        for (Cupom cupom : cupomService.listarPorRestaurante(restauranteId)) {
            String data = cupom.getValidade().format(FORMATO_VALIDADE);
            cupons.addElement(cupom.toString().replace("até " + cupom.getValidade() + ")", "até " + data + ")"));
        }
    }
}
