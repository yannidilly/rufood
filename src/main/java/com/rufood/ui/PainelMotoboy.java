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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RufoodException;
import com.rufood.model.Avaliacao;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Usuario;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.repository.CupomRepositorio;
import com.rufood.repository.PedidoRepositorio;
import com.rufood.repository.Repositorio;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.CupomService;
import com.rufood.service.MotoboyService;
import com.rufood.service.MotoboyService.ExtratoEntregas;
import com.rufood.service.MotoboyService.ItemExtratoEntrega;
import com.rufood.service.MotoboyService.PedidoDisponivel;
import com.rufood.service.MotoboyService.PedidoMotoboy;

/**
 * Painel principal da área do {@link Motoboy} (GUI-05), reunindo preferências (MOT-01),
 * entregas disponíveis e assumidas (MOT-02, MOT-03, MOT-04, MOT-06) e extrato (MOT-05).
 */
@SuppressWarnings("serial")
public final class PainelMotoboy extends JPanel {

    private final Motoboy motoboy;
    private final MotoboyService motoboyService;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Usuario> usuarioRepositorio;
    private final AvaliacaoRepositorio avaliacaoRepositorio;

    private JCheckBox chkDisponivel;
    private JTextField txtFreteMinimo;
    private JTextField txtVolumeMaximo;

    private DefaultTableModel modeloDisponiveis;
    private JTable tabelaDisponiveis;
    private List<PedidoDisponivel> cacheDisponiveis = List.of();

    private DefaultTableModel modeloMeusPedidos;
    private JTable tabelaMeusPedidos;
    private JTextField txtCodigoEntrega;
    private List<PedidoMotoboy> cacheMeusPedidos = List.of();

    private DefaultTableModel modeloExtrato;
    private DefaultTableModel modeloGanhosDiarios;
    private JLabel lblGanhoTotal;

    /**
     * Cria o painel com os dados reais armazenados em arquivo (usuários, cardápio, cupons e pedidos).
     */
    public PainelMotoboy(Motoboy motoboy) {
        this(motoboy, new UsuarioRepositorio(), new CardapioRepositorio(), new CupomRepositorio(),
                new AvaliacaoRepositorio());
    }

    private PainelMotoboy(Motoboy motoboy, UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio, CupomRepositorio cupomRepositorio,
            AvaliacaoRepositorio avaliacaoRepositorio) {
        this(motoboy, criarRepositorioPedidos(usuarioRepositorio, cardapioRepositorio, cupomRepositorio),
                usuarioRepositorio, avaliacaoRepositorio);
    }

    public PainelMotoboy(Motoboy motoboy, Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Usuario> usuarioRepositorio, AvaliacaoRepositorio avaliacaoRepositorio) {
        this.motoboy = motoboy;
        this.motoboyService = new MotoboyService();
        this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio, "Informe um repositório de pedidos.");
        this.usuarioRepositorio = usuarioRepositorio;
        this.avaliacaoRepositorio = avaliacaoRepositorio;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Preferências", criarAbaPreferencias());
        abas.addTab("Entregas Disponíveis", criarAbaDisponiveis());
        abas.addTab("Meus Pedidos", criarAbaMeusPedidos());
        abas.addTab("Extrato", criarAbaExtrato());

        add(abas, BorderLayout.CENTER);
        atualizarTudo();
    }

    private JPanel criarAbaPreferencias() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        chkDisponivel = new JCheckBox("Disponível para entregas", motoboy.isDisponivel());
        txtFreteMinimo = new JTextField(String.valueOf(motoboy.getFreteMinimo()), 12);
        txtVolumeMaximo = new JTextField(String.valueOf(motoboy.getVolumeMaximo()), 12);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        painel.add(chkDisponivel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        painel.add(new JLabel("Frete mínimo (R$):"), gbc);
        gbc.gridx = 1;
        painel.add(txtFreteMinimo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        painel.add(new JLabel("Volume máximo:"), gbc);
        gbc.gridx = 1;
        painel.add(txtVolumeMaximo, gbc);

        JButton btnSalvar = new JButton("Salvar Preferências");
        btnSalvar.addActionListener(e -> salvarPreferencias());
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        painel.add(btnSalvar, gbc);

        return painel;
    }

    private JPanel criarAbaDisponiveis() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        modeloDisponiveis = new DefaultTableModel(
                new Object[] { "Restaurante", "Retirada", "Destino", "Distância (km)", "Frete (R$)", "Volume" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaDisponiveis = new JTable(modeloDisponiveis);
        tabelaDisponiveis.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(tabelaDisponiveis), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> carregarDisponiveis());
        JButton btnAssumir = new JButton("Assumir Entrega");
        btnAssumir.addActionListener(e -> assumirEntregaSelecionada());
        botoes.add(btnAtualizar);
        botoes.add(btnAssumir);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaMeusPedidos() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        modeloMeusPedidos = new DefaultTableModel(
                new Object[] { "Pedido", "Restaurante", "Retirada", "Destino", "Frete (R$)", "Situação" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaMeusPedidos = new JTable(modeloMeusPedidos);
        tabelaMeusPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(tabelaMeusPedidos), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        rodape.add(new JLabel("Código de entrega:"));
        txtCodigoEntrega = new JTextField(10);
        rodape.add(txtCodigoEntrega);

        JButton btnEncerrar = new JButton("Encerrar Entrega");
        btnEncerrar.addActionListener(e -> encerrarEntregaSelecionada());
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> carregarMeusPedidos());
        rodape.add(btnEncerrar);
        rodape.add(btnAtualizar);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaExtrato() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        modeloExtrato = new DefaultTableModel(
                new Object[] { "Data", "Pedido", "Frete", "Gorjeta", "Total" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modeloGanhosDiarios = new DefaultTableModel(new Object[] { "Data", "Ganho do dia" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JScrollPane entregas = new JScrollPane(new JTable(modeloExtrato));
        entregas.setBorder(BorderFactory.createTitledBorder("Entregas"));
        JScrollPane porDia = new JScrollPane(new JTable(modeloGanhosDiarios));
        porDia.setBorder(BorderFactory.createTitledBorder("Ganhos por dia"));

        JPanel tabelas = new JPanel(new GridLayout(2, 1, 0, 8));
        tabelas.add(entregas);
        tabelas.add(porDia);
        painel.add(tabelas, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout(8, 4));
        lblGanhoTotal = new JLabel("Ganho total: " + formatarValor(BigDecimal.ZERO));
        JButton btnAtualizar = new JButton("Atualizar Extrato");
        btnAtualizar.addActionListener(e -> carregarExtrato());
        rodape.add(lblGanhoTotal, BorderLayout.WEST);
        rodape.add(btnAtualizar, BorderLayout.EAST);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void salvarPreferencias() {
        try {
            double freteMinimo = Double.parseDouble(txtFreteMinimo.getText().trim().replace(',', '.'));
            int volumeMaximo = Integer.parseInt(txtVolumeMaximo.getText().trim());
            motoboy.atualizarPreferencias(chkDisponivel.isSelected(), freteMinimo, volumeMaximo);
            if (usuarioRepositorio != null) {
                usuarioRepositorio.salvar(motoboy);
            }
            carregarDisponiveis();
            JOptionPane.showMessageDialog(this, "Preferências atualizadas com sucesso.",
                    "Preferências", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            exibirErro("Informe valores numéricos válidos para frete mínimo e volume máximo.");
        } catch (RufoodException ex) {
            exibirErro(ex.getMessage());
        }
    }

    private void assumirEntregaSelecionada() {
        int linha = tabelaDisponiveis.getSelectedRow();
        if (linha < 0 || linha >= cacheDisponiveis.size()) {
            exibirErro("Selecione um pedido disponível para assumir.");
            return;
        }
        try {
            Pedido pedido = cacheDisponiveis.get(linha).getPedido();
            motoboyService.assumirEntrega(motoboy, pedido, pedidoRepositorio);
            atualizarTudo();
            JOptionPane.showMessageDialog(this, "Entrega assumida com sucesso!",
                    "Entrega", JOptionPane.INFORMATION_MESSAGE);
        } catch (RufoodException ex) {
            exibirErro(ex.getMessage());
        }
    }

    private void encerrarEntregaSelecionada() {
        int linha = tabelaMeusPedidos.getSelectedRow();
        if (linha < 0 || linha >= cacheMeusPedidos.size()) {
            exibirErro("Selecione um pedido para encerrar a entrega.");
            return;
        }
        String codigo = txtCodigoEntrega.getText().trim();
        if (codigo.isEmpty()) {
            exibirErro("Informe o código de entrega fornecido pelo cliente.");
            return;
        }
        try {
            Pedido pedido = cacheMeusPedidos.get(linha).getPedido();
            // Valida motoboy responsável, situação EM_ENTREGA e código informado pelo cliente (CLI-07)
            motoboyService.encerrarEntrega(motoboy, pedido, codigo);
            pedidoRepositorio.salvar(pedido);
            txtCodigoEntrega.setText("");
            atualizarTudo();
            JOptionPane.showMessageDialog(this, "Entrega encerrada com sucesso!",
                    "Entrega", JOptionPane.INFORMATION_MESSAGE);
        } catch (RufoodException ex) {
            exibirErro(ex.getMessage());
        }
    }

    // Se a primeira leitura falhar, as demais falhariam pelo mesmo motivo: o erro é mostrado uma única vez
    private void atualizarTudo() {
        if (carregarDisponiveis() && carregarMeusPedidos()) {
            carregarExtrato();
        }
    }

    // Os métodos de carga devolvem false (depois de mostrar o erro) quando não conseguem ler os dados
    private boolean carregarDisponiveis() {
        try {
            cacheDisponiveis = motoboyService.listarPedidosDisponiveis(motoboy, pedidoRepositorio);
            modeloDisponiveis.setRowCount(0);
            for (PedidoDisponivel item : cacheDisponiveis) {
                modeloDisponiveis.addRow(new Object[] {
                        item.getNomeRestaurante(),
                        formatarCoordenadas(item.getEnderecoRetirada()),
                        formatarCoordenadas(item.getEnderecoDestino()),
                        String.format("%.1f", item.getDistanciaKm()),
                        item.getFrete(),
                        item.getVolume()
                });
            }
            return true;
        } catch (RufoodException ex) {
            exibirErro(ex.getMessage());
            return false;
        }
    }

    private boolean carregarMeusPedidos() {
        try {
            cacheMeusPedidos = motoboyService.listarPedidosDoMotoboy(motoboy, pedidoRepositorio);
            modeloMeusPedidos.setRowCount(0);
            for (PedidoMotoboy item : cacheMeusPedidos) {
                Pedido pedido = item.getPedido();
                modeloMeusPedidos.addRow(new Object[] {
                        pedido.getId(),
                        pedido.getRestaurante() != null ? pedido.getRestaurante().getNome() : "-",
                        formatarCoordenadas(pedido.getRestaurante() != null
                                ? pedido.getRestaurante().getEndereco() : null),
                        formatarCoordenadas(pedido),
                        String.format("%.2f", pedido.getFrete()),
                        item.getSituacao()
                });
            }
            return true;
        } catch (RufoodException ex) {
            exibirErro(ex.getMessage());
            return false;
        }
    }

    // Destino = coordenadas X e Y do endereço do cliente do pedido
    private static String formatarCoordenadas(Pedido pedido) {
        Endereco endereco = pedido.getCliente() != null && pedido.getCliente().getEndereco() != null
                ? pedido.getCliente().getEndereco()
                : pedido.getEndereco();
        return formatarCoordenadas(endereco);
    }

    private static String formatarCoordenadas(Endereco endereco) {
        return endereco == null ? "-" : "X: " + endereco.getX() + ", Y: " + endereco.getY();
    }

    private boolean carregarExtrato() {
        try {
            List<Avaliacao> avaliacoes = avaliacaoRepositorio != null
                    ? avaliacaoRepositorio.carregar()
                    : List.of();
            ExtratoEntregas extrato = motoboyService.gerarExtrato(motoboy, pedidoRepositorio.listar(), avaliacoes);
            modeloExtrato.setRowCount(0);
            for (ItemExtratoEntrega item : extrato.getItens()) {
                modeloExtrato.addRow(new Object[] {
                        formatarData(item.getDataEntrega()),
                        item.getPedido().getId(),
                        formatarValor(item.getFrete()),
                        formatarValor(item.getGorjeta()),
                        formatarValor(item.getTotalEntrega())
                });
            }
            modeloGanhosDiarios.setRowCount(0);
            List<Map.Entry<LocalDate, BigDecimal>> dias = new ArrayList<>(extrato.getGanhosDiarios().entrySet());
            // dias mais recentes primeiro; entregas sem data registrada (anteriores ao registro da data) por último
            dias.sort(Map.Entry.comparingByKey(Comparator.nullsLast(Comparator.<LocalDate>reverseOrder())));
            for (Map.Entry<LocalDate, BigDecimal> dia : dias) {
                modeloGanhosDiarios.addRow(new Object[] { formatarData(dia.getKey()), formatarValor(dia.getValue()) });
            }
            lblGanhoTotal.setText("Ganho total: " + formatarValor(extrato.getGanhoTotal()));
            return true;
        } catch (RufoodException ex) {
            exibirErro(ex.getMessage());
            return false;
        }
    }

    // Valor em reais no padrão brasileiro (ex.: R$ 12,50)
    static String formatarValor(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.of("pt", "BR")).format(valor);
    }

    // Data no padrão brasileiro; "—" quando a entrega não tem data registrada
    static String formatarData(LocalDate data) {
        return data == null ? "—" : data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private void exibirErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Monta o repositório de pedidos com os dados do arquivo. Em caso de falha de leitura, devolve um
     * repositório que repete o erro original, para que a tela mostre o motivo real em vez de abrir vazia.
     */
    private static Repositorio<Pedido> criarRepositorioPedidos(UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio, CupomRepositorio cupomRepositorio) {
        try {
            List<Usuario> usuarios = usuarioRepositorio.listar();
            List<EntradaCardapio> cardapio = cardapioRepositorio.carregar();
            CupomService cupons = new CupomService();
            cupons.carregar(cupomRepositorio.carregar());
            return new PedidoRepositorio(usuarios, cardapio, cupons);
        } catch (PersistenciaException e) {
            return new RepositorioIndisponivel(e);
        }
    }

    // Repositório usado quando os dados não puderam ser lidos: toda operação falha com a causa original
    private static final class RepositorioIndisponivel implements Repositorio<Pedido> {
        private final PersistenciaException causa;

        private RepositorioIndisponivel(PersistenciaException causa) {
            this.causa = new PersistenciaException("Não foi possível ler os dados da aplicação: " + causa.getMessage(),
                    causa);
        }

        @Override
        public void salvar(Pedido pedido) throws PersistenciaException {
            throw causa;
        }

        @Override
        public Pedido buscar(int id) throws PersistenciaException {
            throw causa;
        }

        @Override
        public List<Pedido> listar() throws PersistenciaException {
            throw causa;
        }

        @Override
        public void remover(int id) throws PersistenciaException {
            throw causa;
        }
    }
}
