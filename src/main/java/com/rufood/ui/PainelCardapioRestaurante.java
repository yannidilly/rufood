package com.rufood.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.Secao;
import com.rufood.service.CardapioService;

@SuppressWarnings("serial")
public final class PainelCardapioRestaurante extends JPanel {
    private final Restaurante restaurante;
    private final CardapioService cardapioService;
    private final JComboBox<String> secoes = new JComboBox<>();
    private final DefaultListModel<String> nomesProdutos = new DefaultListModel<>();
    private final JList<String> lista = new JList<>(nomesProdutos);
    private final DefaultListModel<String> pratosDoDia = new DefaultListModel<>();
    private final JButton cadastrar = new JButton("Cadastrar produto");
    private final JButton editar = new JButton("Editar");
    private final JButton remover = new JButton("Remover");
    private List<Produto> produtosExibidos;


    public PainelCardapioRestaurante(Restaurante restaurante, CardapioService cardapioService) {
        super(new BorderLayout(8, 8));
        this.restaurante = restaurante;
        this.cardapioService = cardapioService;
        try {
            cardapioService.carregar(restaurante);
        } catch (PersistenciaException e) {
            add(new JLabel("Não foi possível carregar o cardápio: " + e.getMessage()), BorderLayout.CENTER);
            return;
        }

        JPanel topo = new JPanel();
        JButton novaSecao = new JButton("Criar seção");
        topo.add(new JLabel("Seção"));
        topo.add(secoes);
        topo.add(novaSecao);
        add(topo, BorderLayout.NORTH);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel listas = new JPanel(new GridLayout(1, 2, 8, 0));
        listas.add(new JScrollPane(lista));
        JScrollPane destaque = new JScrollPane(new JList<>(pratosDoDia));
        destaque.setBorder(BorderFactory.createTitledBorder("Pratos do dia"));
        listas.add(destaque);
        add(listas, BorderLayout.CENTER);

        JPanel acoes = new JPanel();
        acoes.add(cadastrar);
        acoes.add(editar);
        acoes.add(remover);
        add(acoes, BorderLayout.SOUTH);

        secoes.addActionListener(evento -> atualizarProdutos());
        lista.addListSelectionListener(evento -> atualizarBotoes());
        novaSecao.addActionListener(evento -> criarSecao());
        cadastrar.addActionListener(evento -> abrirFormulario(null));
        editar.addActionListener(evento -> abrirFormulario(produtoSelecionado()));
        remover.addActionListener(evento -> removerProduto());
        for (Secao secao : restaurante.getCardapio()) {
            secoes.addItem(secao.getNome());
        }
        atualizarProdutos();
    }

    private void atualizarProdutos() {
        nomesProdutos.clear();
        int indiceSecao = secoes.getSelectedIndex();
        produtosExibidos = List.of();
        if (indiceSecao >= 0) {
            produtosExibidos = restaurante.getCardapio().get(indiceSecao).getProdutos();
            for (Produto produto : produtosExibidos) {
                String disponibilidade = produto.isDisponivel() ? "disponível" : "indisponível";
                String destaque = produto.isPratoDoDia() ? " | prato do dia" : "";
                nomesProdutos.addElement(String.format("%s | R$ %.2f | %s%s",
                        produto.getNome(), produto.getPreco(), disponibilidade, destaque));
            }
        }
        pratosDoDia.clear();
        for (Produto produto : restaurante.getPratosDoDia()) {
            pratosDoDia.addElement(produto.getNome());
        }
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        cadastrar.setEnabled(secoes.getSelectedIndex() >= 0);
        editar.setEnabled(!lista.isSelectionEmpty());
        remover.setEnabled(!lista.isSelectionEmpty());
    }

    private Produto produtoSelecionado() {
        return produtosExibidos.get(lista.getSelectedIndex());
    }

    private void criarSecao() {
        String nome = JOptionPane.showInputDialog(this, "Nome da seção");
        if (nome == null) {
            return;
        }
        try {
            restaurante.adicionarSecao(nome);
            secoes.addItem(nome.trim());
            secoes.setSelectedItem(nome.trim());
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void abrirFormulario(Produto atual) {
        JTextField nome = new JTextField(atual == null ? "" : atual.getNome(), 20);
        JTextField descricao = new JTextField(atual == null ? "" : atual.getDescricao(), 20);
        JTextField preco = new JTextField(atual == null ? "" : String.valueOf(atual.getPreco()), 10);
        JCheckBox disponivel = new JCheckBox("Disponível", atual == null || atual.isDisponivel());
        JCheckBox pratoDoDia = new JCheckBox("Prato do dia", atual != null && atual.isPratoDoDia());

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.add(new JLabel("Nome"));
        campos.add(nome);
        campos.add(new JLabel("Descrição"));
        campos.add(descricao);
        campos.add(new JLabel("Preço (R$)"));
        campos.add(preco);
        campos.add(disponivel);
        campos.add(pratoDoDia);

        String titulo = atual == null ? "Cadastrar produto" : "Editar produto";
        while (JOptionPane.showConfirmDialog(this, campos, titulo, JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {
            try {
                double valor = Double.parseDouble(preco.getText().trim().replace(',', '.'));
                String secao = (String) secoes.getSelectedItem();
                if (atual == null) {
                    cardapioService.cadastrar(restaurante, secao, nome.getText(), descricao.getText(),
                            valor, disponivel.isSelected(), pratoDoDia.isSelected());
                } else {
                    cardapioService.editar(restaurante, secao, atual, nome.getText(), descricao.getText(),
                            valor, disponivel.isSelected(), pratoDoDia.isSelected());
                }
                atualizarProdutos();
                return;
            } catch (NumberFormatException e) {
                mostrarErro("Informe um preço numérico.");
            } catch (ValidacaoException | PersistenciaException e) {
                mostrarErro(e.getMessage());
            }
        }
    }

    private void removerProduto() {
        Produto produto = produtoSelecionado();
        if (JOptionPane.showConfirmDialog(this, "Remover " + produto.getNome() + "?", "Remover produto",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            cardapioService.remover(restaurante, (String) secoes.getSelectedItem(), produto);
            atualizarProdutos();
        } catch (ValidacaoException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Cardápio", JOptionPane.ERROR_MESSAGE);
    }
}
