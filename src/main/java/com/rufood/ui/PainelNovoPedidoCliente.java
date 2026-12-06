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
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RufoodException;
import com.rufood.model.Avaliavel;
import com.rufood.model.Cliente;
import com.rufood.model.Item;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.RestauranteConsultavel;
import com.rufood.model.ResumoPedido;
import com.rufood.model.Secao;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.service.BuscaRestauranteService.FonteRestaurantes;
import com.rufood.service.ConfirmarPedidoService;
import com.rufood.service.MontarPedidoService;
import com.rufood.ui.PainelBuscaRestaurantes.CarregadorCardapio;

/** Aba de montagem, cupom e confirmação de pedido do cliente (CLI-03 / CLI-04 / GUI-03). */
public class PainelNovoPedidoCliente extends JPanel {

    private static final class ItemCardapioCombo {
        private final Produto produto;
        private final String rotulo;

        private ItemCardapioCombo(Produto produto, String rotulo) {
            this.produto = produto;
            this.rotulo = rotulo;
        }

        private Produto getProduto() {
            return produto;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    private static final class OpcaoRestaurante {
        private final Restaurante restaurante;

        private OpcaoRestaurante(Restaurante restaurante) {
            this.restaurante = restaurante;
        }

        private Restaurante getRestaurante() {
            return restaurante;
        }

        @Override
        public String toString() {
            return Avaliavel.formatarNomeComMedia(restaurante.getNome(), restaurante)
                    + " (" + restaurante.getTipoComida() + ")";
        }
    }

    private final Cliente cliente;
    private final FonteRestaurantes fonteRestaurantes;
    private final CarregadorCardapio carregadorCardapio;
    private final List<Pedido> pedidos;
    private final Runnable aoCriarPedido;
    private final MontarPedidoService montarPedidoService;
    private final ConfirmarPedidoService confirmarPedidoService;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Usuario> usuarioRepositorio;

    private final JComboBox<OpcaoRestaurante> comboRestaurante = new JComboBox<>();
    private final JComboBox<ItemCardapioCombo> comboProduto = new JComboBox<>();
    private final JSpinner spinnerQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JTextField campoCupom = new JTextField(10);
    private final DefaultListModel<String> modeloItens = new DefaultListModel<>();
    private final JLabel labelResumo = new JLabel("Subtotal: R$ 0,00 | Frete: R$ 0,00 | Total: R$ 0,00");
    private final JLabel mensagem = new JLabel(" ");

    private Pedido pedidoAtual;

    public PainelNovoPedidoCliente(
            Cliente cliente,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio,
            List<Pedido> pedidos,
            Runnable aoCriarPedido) {
        this(
                cliente,
                fonteRestaurantes,
                carregadorCardapio,
                pedidos,
                aoCriarPedido,
                new MontarPedidoService(List::of),
                new ConfirmarPedidoService(),
                null,
                null);
    }

    public PainelNovoPedidoCliente(
            Cliente cliente,
            FonteRestaurantes fonteRestaurantes,
            CarregadorCardapio carregadorCardapio,
            List<Pedido> pedidos,
            Runnable aoCriarPedido,
            MontarPedidoService montarPedidoService,
            ConfirmarPedidoService confirmarPedidoService,
            Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Usuario> usuarioRepositorio) {
        super(new BorderLayout(8, 8));
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.fonteRestaurantes = Objects.requireNonNull(fonteRestaurantes, "fonteRestaurantes");
        this.carregadorCardapio = carregadorCardapio;
        this.pedidos = Objects.requireNonNull(pedidos, "pedidos");
        this.aoCriarPedido = aoCriarPedido;
        this.montarPedidoService = Objects.requireNonNull(montarPedidoService, "montarPedidoService");
        this.confirmarPedidoService = Objects.requireNonNull(confirmarPedidoService, "confirmarPedidoService");
        this.pedidoRepositorio = pedidoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(criarPainelSelecao(), BorderLayout.NORTH);
        add(criarPainelCarrinho(), BorderLayout.CENTER);
        add(criarPainelRodape(), BorderLayout.SOUTH);

        carregarRestaurantes();
    }

    private JPanel criarPainelSelecao() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        comboRestaurante.addActionListener(evento -> aoTrocarRestaurante());

        JButton botaoAdicionar = new JButton("Adicionar item");
        botaoAdicionar.addActionListener(evento -> adicionarItem());

        painel.add(new JLabel("Restaurante:"));
        painel.add(comboRestaurante);
        painel.add(new JLabel("Produto:"));
        painel.add(comboProduto);
        painel.add(new JLabel("Qtd:"));
        painel.add(spinnerQuantidade);
        painel.add(botaoAdicionar);
        return painel;
    }

    private JSplitPane criarPainelCarrinho() {
        JList<String> listaItens = new JList<>(modeloItens);
        listaItens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel painelLista = new JPanel(new BorderLayout(4, 4));
        painelLista.add(new JLabel("Itens do pedido atual"), BorderLayout.NORTH);
        painelLista.add(new JScrollPane(listaItens), BorderLayout.CENTER);

        JPanel painelResumo = new JPanel(new BorderLayout(4, 4));
        painelResumo.add(new JLabel("Resumo"), BorderLayout.NORTH);
        painelResumo.add(labelResumo, BorderLayout.CENTER);

        JSplitPane divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelLista, painelResumo);
        divisao.setResizeWeight(0.8);
        return divisao;
    }

    private JPanel criarPainelRodape() {
        JPanel rodape = new JPanel(new BorderLayout(8, 4));
        JPanel barraCupom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton botaoCupom = new JButton("Aplicar cupom");
        botaoCupom.addActionListener(evento -> aplicarCupom());
        barraCupom.add(new JLabel("Cupom:"));
        barraCupom.add(campoCupom);
        barraCupom.add(botaoCupom);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        JButton botaoLimpar = new JButton("Limpar");
        botaoLimpar.addActionListener(evento -> reiniciarPedidoAtual());

        JButton botaoFinalizar = new JButton("Enviar pedido");
        botaoFinalizar.addActionListener(evento -> finalizarPedido());

        botoes.add(botaoLimpar);
        botoes.add(botaoFinalizar);
        rodape.add(barraCupom, BorderLayout.NORTH);
        rodape.add(mensagem, BorderLayout.CENTER);
        rodape.add(botoes, BorderLayout.EAST);
        return rodape;
    }

    private void carregarRestaurantes() {
        comboRestaurante.removeAllItems();
        try {
            for (RestauranteConsultavel item : fonteRestaurantes.carregar()) {
                if (item instanceof Restaurante) {
                    comboRestaurante.addItem(new OpcaoRestaurante((Restaurante) item));
                }
            }
            if (comboRestaurante.getItemCount() == 0) {
                mensagem.setText("Nenhum restaurante disponível para pedido.");
            }
        } catch (PersistenciaException e) {
            mensagem.setText("Erro ao carregar restaurantes: " + e.getMessage());
        }
    }

    private void aoTrocarRestaurante() {
        comboProduto.removeAllItems();
        reiniciarPedidoAtual();

        OpcaoRestaurante opcao = (OpcaoRestaurante) comboRestaurante.getSelectedItem();
        if (opcao == null) {
            return;
        }
        for (Secao secao : obterSecoes(opcao.getRestaurante())) {
            for (Produto produto : secao.getProdutos()) {
                double preco = Math.round(produto.getPreco() * 100) / 100.0;
                String rotulo = secao.getNome() + " - " + produto.getNome() + " (R$ " + preco + ")";
                comboProduto.addItem(new ItemCardapioCombo(produto, rotulo));
            }
        }
    }

    private List<Secao> obterSecoes(Restaurante restaurante) {
        List<Secao> emMemoria = restaurante.getCardapio();
        if (!emMemoria.isEmpty() || carregadorCardapio == null) {
            return emMemoria;
        }
        try {
            List<Secao> carregadas = new ArrayList<>(carregadorCardapio.carregar(restaurante));
            if (!carregadas.isEmpty()) {
                restaurante.substituirCardapio(carregadas);
            }
            return carregadas;
        } catch (PersistenciaException e) {
            mensagem.setText(e.getMessage());
            return List.of();
        }
    }

    private void adicionarItem() {
        OpcaoRestaurante opcao = (OpcaoRestaurante) comboRestaurante.getSelectedItem();
        ItemCardapioCombo escolhido = (ItemCardapioCombo) comboProduto.getSelectedItem();
        if (opcao == null || escolhido == null) {
            mensagem.setText("Selecione um restaurante e um produto.");
            return;
        }
        int quantidade = (Integer) spinnerQuantidade.getValue();
        try {
            if (pedidoAtual == null) {
                pedidoAtual = montarPedidoService.iniciarPedido(cliente, opcao.getRestaurante(), cliente.getEndereco());
            }
            montarPedidoService.adicionarItem(cliente, pedidoAtual, escolhido.getProduto(), quantidade);
            atualizarResumoPedido();
            mensagem.setText("Item adicionado ao pedido.");
        } catch (ItemInvalidoException | RufoodException | RuntimeException e) {
            mensagem.setText(e.getMessage());
        }
    }

    private void aplicarCupom() {
        if (pedidoAtual == null || pedidoAtual.getItens().isEmpty()) {
            mensagem.setText("Adicione ao menos um item antes de aplicar um cupom.");
            return;
        }
        try {
            montarPedidoService.aplicarCupom(cliente, pedidoAtual, campoCupom.getText());
            atualizarResumoPedido();
            mensagem.setText("Cupom aplicado ao pedido.");
        } catch (RufoodException | RuntimeException e) {
            mensagem.setText(e.getMessage());
        }
    }

    private void finalizarPedido() {
        if (pedidoAtual == null || pedidoAtual.getItens().isEmpty()) {
            mensagem.setText("Adicione ao menos um item antes de enviar o pedido.");
            return;
        }
        try {
            confirmarPedidoService.confirmar(cliente, pedidoAtual);
            if (pedidoRepositorio != null) {
                pedidoRepositorio.salvar(pedidoAtual);
            }
            if (usuarioRepositorio != null) {
                usuarioRepositorio.salvar(cliente);
            }
            pedidos.add(pedidoAtual);
            mensagem.setText("Pedido #" + pedidoAtual.getId() + " enviado (" + pedidoAtual.getStatus() + ").");
            pedidoAtual = null;
            campoCupom.setText("");
            modeloItens.clear();
            labelResumo.setText("Subtotal: R$ 0,00 | Frete: R$ 0,00 | Total: R$ 0,00");
            if (aoCriarPedido != null) {
                aoCriarPedido.run();
            }
        } catch (RufoodException | RuntimeException e) {
            mensagem.setText(e.getMessage());
        }
    }

    private void reiniciarPedidoAtual() {
        pedidoAtual = null;
        campoCupom.setText("");
        modeloItens.clear();
        labelResumo.setText("Subtotal: R$ 0,00 | Frete: R$ 0,00 | Total: R$ 0,00");
        mensagem.setText(" ");
    }

    private void atualizarResumoPedido() {
        modeloItens.clear();
        for (Item item : pedidoAtual.getItens()) {
            double precoItem = Math.round(item.getPreco() * 100) / 100.0;
            modeloItens.addElement(item.getQuantidade() + "x "
                    + item.getProduto().getNome() + " - R$ " + precoItem);
        }
        try {
            ResumoPedido resumo = montarPedidoService.gerarResumo(cliente, pedidoAtual);
            double subtotal = Math.round(resumo.getValorItens() * 100) / 100.0;
            double desconto = Math.round(resumo.getDesconto() * 100) / 100.0;
            double frete = Math.round(resumo.getFrete() * 100) / 100.0;
            double total = Math.round(resumo.getTotal() * 100) / 100.0;
            labelResumo.setText("Subtotal: R$ " + subtotal + " | Desconto: R$ " + desconto
                    + " | Frete: R$ " + frete + " | Total: R$ " + total);
        } catch (RufoodException e) {
            mensagem.setText(e.getMessage());
        }
    }
}

