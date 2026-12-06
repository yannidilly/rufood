package com.rufood.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.Secao;
import com.rufood.service.BuscaRestauranteService;
import com.rufood.service.BuscaRestauranteService.CriterioBusca;
import com.rufood.service.BuscaRestauranteService.FonteRestaurantes;
import com.rufood.service.BuscaRestauranteService.RespostaBusca;
import com.rufood.service.BuscaRestauranteService.ResultadoBusca;

/** Aba de busca de restaurantes e consulta de cardápio do cliente (CLI-01 / CLI-02 / GUI-03). */
@SuppressWarnings("serial")
public final class PainelBuscaRestaurantes extends JPanel {

    /** Carrega as seções do cardápio de um restaurante quando não estiverem em memória. */
    @FunctionalInterface
    public interface CarregadorCardapio {
        List<Secao> carregar(Restaurante restaurante) throws PersistenciaException;
    }

    private final Cliente cliente;
    private final BuscaRestauranteService buscaService;
    private final FonteRestaurantes fonteRestaurantes;
    private final CarregadorCardapio carregadorCardapio;

    private final JTextField campoBusca = new JTextField(20);
    private final JComboBox<CriterioBusca> comboCriterio = new JComboBox<>(CriterioBusca.values());
    private final JLabel mensagem = new JLabel(" ");
    private final DefaultListModel<ResultadoBusca> modeloRestaurantes = new DefaultListModel<>();
    private final JList<ResultadoBusca> listaRestaurantes = new JList<>(modeloRestaurantes);
    private final DefaultListModel<String> modeloCardapio = new DefaultListModel<>();

    public PainelBuscaRestaurantes(
            Cliente cliente,
            BuscaRestauranteService buscaService,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio) {
        super(new BorderLayout(8, 8));
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.buscaService = Objects.requireNonNull(buscaService, "buscaService");
        this.fonteRestaurantes = Objects.requireNonNull(fonteRestaurantes, "fonteRestaurantes");
        this.carregadorCardapio = carregadorCardapio;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(criarBarraBusca(), BorderLayout.NORTH);
        add(criarAreaPrincipal(), BorderLayout.CENTER);
        add(mensagem, BorderLayout.SOUTH);

        executarBusca();
    }

    private JPanel criarBarraBusca() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton botaoBuscar = new JButton("Buscar");
        botaoBuscar.addActionListener(evento -> executarBusca());
        campoBusca.addActionListener(evento -> executarBusca());

        barra.add(new JLabel("Buscar por:"));
        barra.add(comboCriterio);
        barra.add(campoBusca);
        barra.add(botaoBuscar);
        return barra;
    }

    private JSplitPane criarAreaPrincipal() {
        listaRestaurantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaRestaurantes.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                exibirCardapioSelecionado();
            }
        });

        JPanel painelEsquerda = new JPanel(new BorderLayout(4, 4));
        painelEsquerda.add(new JLabel("Restaurantes"), BorderLayout.NORTH);
        painelEsquerda.add(new JScrollPane(listaRestaurantes), BorderLayout.CENTER);

        JPanel painelDireita = new JPanel(new BorderLayout(4, 4));
        painelDireita.add(new JLabel("Cardápio do restaurante selecionado"), BorderLayout.NORTH);
        painelDireita.add(new JScrollPane(new JList<>(modeloCardapio)), BorderLayout.CENTER);

        JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, painelEsquerda, painelDireita);
        divisao.setResizeWeight(0.45);
        return divisao;
    }

    private void executarBusca() {
        modeloRestaurantes.clear();
        modeloCardapio.clear();
        try {
            CriterioBusca criterio = (CriterioBusca) comboCriterio.getSelectedItem();
            RespostaBusca resposta = buscaService.buscarComMensagem(
                    cliente, fonteRestaurantes, campoBusca.getText(), criterio, Map.of());
            for (ResultadoBusca resultado : resposta.getResultados()) {
                modeloRestaurantes.addElement(resultado);
            }
            mensagem.setText(resposta.getMensagem().isEmpty() ? " " : resposta.getMensagem());
            if (!modeloRestaurantes.isEmpty()) {
                listaRestaurantes.setSelectedIndex(0);
            }
        } catch (ValidacaoException e) {
            mensagem.setText(e.getMessage());
        }
    }

    private void exibirCardapioSelecionado() {
        modeloCardapio.clear();
        ResultadoBusca selecionado = listaRestaurantes.getSelectedValue();
        if (selecionado == null) {
            return;
        }
        Restaurante restaurante = selecionado.getRestauranteSeDisponivel();
        if (restaurante == null) {
            modeloCardapio.addElement("Cardápio indisponível para este registro.");
            return;
        }
        List<Secao> secoes = obterSecoes(restaurante);
        if (secoes.isEmpty()) {
            modeloCardapio.addElement("Nenhum produto cadastrado no cardápio.");
            return;
        }
        adicionarPratosDoDia(secoes);
        for (Secao secao : secoes) {
            modeloCardapio.addElement(secao.getNome());
            for (Produto produto : secao.getProdutos()) {
                modeloCardapio.addElement("  " + formatarProduto(produto));
            }
        }
    }

    private List<Secao> obterSecoes(Restaurante restaurante) {
        List<Secao> emMemoria = restaurante.getCardapio();
        if (!emMemoria.isEmpty() || carregadorCardapio == null) {
            return emMemoria;
        }
        try {
            return carregadorCardapio.carregar(restaurante);
        } catch (PersistenciaException e) {
            mensagem.setText(e.getMessage());
            return List.of();
        }
    }

    private void adicionarPratosDoDia(List<Secao> secoes) {
        List<Produto> pratos = new ArrayList<>();
        for (Secao secao : secoes) {
            for (Produto produto : secao.getProdutos()) {
                if (produto.isPratoDoDia()) {
                    pratos.add(produto);
                }
            }
        }
        if (pratos.isEmpty()) {
            return;
        }
        modeloCardapio.addElement("Pratos do dia (destaque)");
        for (Produto prato : pratos) {
            modeloCardapio.addElement("  [Prato do dia] " + formatarProduto(prato));
        }
    }

    private String formatarProduto(Produto produto) {
        String estado = produto.isDisponivel() ? "disponível" : "indisponível";
        double preco = Math.round(produto.getPreco() * 100) / 100.0;
        return produto.getNome() + " | R$ " + preco + " | " + estado;
    }
}
