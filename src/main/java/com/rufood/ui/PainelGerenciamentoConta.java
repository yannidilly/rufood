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
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.RufoodException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.service.ContaService;

/**
 * Painel gráfico reutilizável em Swing para gerenciamento da conta do usuário logado (GUI-06),
 * integrado à {@link JanelaPrincipal} e ao {@link ContaService} (CON-03 e CON-04).
 * Estritamente desacoplado das regras de negócio: coleta dados, invoca o serviço real
 * e apresenta feedback visual centralizado via {@link JOptionPane}.
 * Utiliza exclusivamente Layout Managers padrão (sem posicionamento absoluto).
 */
public final class PainelGerenciamentoConta extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String CARD_CLIENTE = "CLIENTE";
    private static final String CARD_RESTAURANTE = "RESTAURANTE";
    private static final String CARD_MOTOBOY = "MOTOBOY";
    private static final String CARD_GENERICO = "GENERICO";

    @FunctionalInterface
    private interface AcaoNegocio {
        void executar() throws RufoodException;
    }

    private final transient ContaService contaService;
    private final transient Runnable aoRemoverContaCallback;
    private final transient Runnable aoVoltarCallback;
    private transient Usuario usuarioAtual;

    private final JLabel lblIdValor = new JLabel();
    private final JLabel lblPerfilValor = new JLabel();
    private final JLabel lblResumoExtraValor = new JLabel();

    // Dados comuns (Usuario)
    private final JTextField txtNome = new JTextField(22);
    private final JTextField txtEmail = new JTextField(22);
    private final JTextField txtCoordenadaX = new JTextField(6);
    private final JTextField txtCoordenadaY = new JTextField(6);

    // Painel dinâmico de campos específicos por perfil (CardLayout)
    private final CardLayout cardLayoutEspecifico = new CardLayout();
    private final JPanel painelCamposEspecificos = new JPanel(cardLayoutEspecifico);

    // Campos de Cliente
    private final JTextField txtCpfCliente = new JTextField(16);
    private final JTextField txtSaldoCliente = new JTextField(12);

    // Campos de Restaurante
    private final JTextField txtCnpjRestaurante = new JTextField(18);
    private final JTextField txtTipoComida = new JTextField(18);
    private final JTextField txtHoraAbertura = new JTextField(6);
    private final JTextField txtHoraFechamento = new JTextField(6);
    private final JTextField txtLimitePedidos = new JTextField(6);
    private final JCheckBox chkRestauranteAberto = new JCheckBox("Restaurante aberto para pedidos");

    // Campos de Motoboy
    private final JTextField txtCpfMotoboy = new JTextField(16);
    private final JTextField txtFreteMinimo = new JTextField(10);
    private final JTextField txtVolumeMaximo = new JTextField(6);
    private final JCheckBox chkMotoboyDisponivel = new JCheckBox("Disponível para entregas");

    // Segurança e exclusão
    private final JPasswordField txtSenhaAtual = new JPasswordField(18);
    private final JPasswordField txtNovaSenha = new JPasswordField(18);

    private final JButton btnVoltar = new JButton("Voltar");
    private final JButton btnSalvarDados = new JButton("Salvar Alterações");
    private final JButton btnRestaurarCampos = new JButton("Restaurar Dados");
    private final JButton btnAlterarSenha = new JButton("Atualizar Senha");
    private final JButton btnRemoverConta = new JButton("Excluir Minha Conta");

    public PainelGerenciamentoConta(Usuario usuarioLogado, ContaService contaService) {
        this(usuarioLogado, contaService, () -> { }, null);
    }

    public PainelGerenciamentoConta(Usuario usuarioLogado,
                                    ContaService contaService,
                                    Runnable aoRemoverContaCallback) {
        this(usuarioLogado, contaService, aoRemoverContaCallback, null);
    }

    public PainelGerenciamentoConta(Usuario usuarioLogado,
                                    ContaService contaService,
                                    Runnable aoRemoverContaCallback,
                                    Runnable aoVoltarCallback) {
        super(new BorderLayout(10, 10));
        if (usuarioLogado == null) {
            throw new IllegalArgumentException("O usuário logado não pode ser nulo.");
        }
        if (contaService == null) {
            throw new IllegalArgumentException("O serviço de conta não pode ser nulo.");
        }
        if (aoRemoverContaCallback == null) {
            throw new IllegalArgumentException("O callback de remoção não pode ser nulo.");
        }

        this.usuarioAtual = usuarioLogado;
        this.contaService = contaService;
        this.aoRemoverContaCallback = aoRemoverContaCallback;
        this.aoVoltarCallback = aoVoltarCallback;

        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        montarEstruturaVisual();
        registrarEventos();
        carregarDadosUsuario(usuarioLogado);
    }

    public final void carregarDadosUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("O usuário a exibir não pode ser nulo.");
        }
        this.usuarioAtual = usuario;
        definirControlesHabilitados(true);

        lblIdValor.setText(Integer.toString(usuario.getId()));
        lblPerfilValor.setText(usuario.descreverPerfil());

        txtNome.setText(usuario.getNome() != null ? usuario.getNome() : "");
        txtEmail.setText(usuario.getEmail() != null ? usuario.getEmail() : "");

        Endereco endereco = usuario.getEndereco();
        if (endereco != null) {
            txtCoordenadaX.setText(Integer.toString(endereco.getX()));
            txtCoordenadaY.setText(Integer.toString(endereco.getY()));
        } else {
            txtCoordenadaX.setText("");
            txtCoordenadaY.setText("");
        }

        txtSenhaAtual.setText("");
        txtNovaSenha.setText("");

        preencherSecaoEspecificaPorPerfil(usuario);
    }

    private void montarEstruturaVisual() {
        JTabbedPane abas = new JTabbedPane();

        JPanel abaCadastro = new JPanel(new BorderLayout(8, 8));
        JPanel containerFormularios = new JPanel(new BorderLayout(8, 8));

        JPanel blocoSuperior = new JPanel(new GridLayout(2, 1, 8, 8));
        blocoSuperior.add(criarPainelDadosComuns());
        blocoSuperior.add(criarPainelEndereco());

        containerFormularios.add(blocoSuperior, BorderLayout.NORTH);
        containerFormularios.add(criarPainelDadosEspecificos(), BorderLayout.CENTER);

        abaCadastro.add(new JScrollPane(containerFormularios), BorderLayout.CENTER);
        abaCadastro.add(criarBarraBotoesCadastro(), BorderLayout.SOUTH);

        abas.addTab("Dados Cadastrais", abaCadastro);
        abas.addTab("Segurança e Exclusão", criarAbaSegurancaERemocao());

        add(criarPainelCabecalhoResumo(), BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarPainelCabecalhoResumo() {
        JPanel topo = new JPanel(new BorderLayout(8, 4));

        JPanel painelResumo = new JPanel(new GridLayout(1, 3, 10, 4));
        painelResumo.setBorder(BorderFactory.createTitledBorder("Identificação da Sessão"));

        JPanel blocoId = new JPanel(new FlowLayout(FlowLayout.LEFT));
        blocoId.add(new JLabel("ID:"));
        blocoId.add(lblIdValor);

        JPanel blocoPerfil = new JPanel(new FlowLayout(FlowLayout.LEFT));
        blocoPerfil.add(new JLabel("Perfil:"));
        blocoPerfil.add(lblPerfilValor);

        JPanel blocoExtra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        blocoExtra.add(lblResumoExtraValor);

        painelResumo.add(blocoId);
        painelResumo.add(blocoPerfil);
        painelResumo.add(blocoExtra);

        topo.add(painelResumo, BorderLayout.CENTER);
        if (aoVoltarCallback != null) {
            JPanel painelBotaoVoltar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            painelBotaoVoltar.add(btnVoltar);
            topo.add(painelBotaoVoltar, BorderLayout.EAST);
        }
        return topo;
    }

    private JPanel criarPainelDadosComuns() {
        JPanel painel = new JPanel(new GridLayout(2, 2, 8, 6));
        painel.setBorder(BorderFactory.createTitledBorder("Dados Pessoais / Cadastrais"));

        painel.add(new JLabel("Nome completo / Fantasia:"));
        painel.add(txtNome);

        painel.add(new JLabel("E-mail de acesso:"));
        painel.add(txtEmail);

        return painel;
    }

    private JPanel criarPainelEndereco() {
        JPanel painel = new JPanel(new GridLayout(2, 2, 8, 6));
        painel.setBorder(BorderFactory.createTitledBorder("Endereço — Coordenadas (km)"));

        painel.add(new JLabel("Coordenada X (inteiro em km):"));
        painel.add(txtCoordenadaX);

        painel.add(new JLabel("Coordenada Y (inteiro em km):"));
        painel.add(txtCoordenadaY);

        return painel;
    }

    private JPanel criarPainelDadosEspecificos() {
        painelCamposEspecificos.setBorder(BorderFactory.createTitledBorder("Dados Específicos do Perfil"));

        // Card Cliente
        JPanel cardCliente = new JPanel(new GridLayout(2, 2, 8, 6));
        txtSaldoCliente.setEditable(false);
        cardCliente.add(new JLabel("CPF:"));
        cardCliente.add(txtCpfCliente);
        cardCliente.add(new JLabel("Saldo disponível (somente leitura):"));
        cardCliente.add(txtSaldoCliente);

        // Card Restaurante
        JPanel cardRestaurante = new JPanel(new GridLayout(6, 2, 8, 6));
        cardRestaurante.add(new JLabel("CNPJ:"));
        cardRestaurante.add(txtCnpjRestaurante);
        cardRestaurante.add(new JLabel("Tipo de comida:"));
        cardRestaurante.add(txtTipoComida);
        cardRestaurante.add(new JLabel("Hora de abertura (0 a 23):"));
        cardRestaurante.add(txtHoraAbertura);
        cardRestaurante.add(new JLabel("Hora de fechamento (0 a 23):"));
        cardRestaurante.add(txtHoraFechamento);
        cardRestaurante.add(new JLabel("Limite de pedidos em andamento:"));
        cardRestaurante.add(txtLimitePedidos);
        cardRestaurante.add(new JLabel("Status de funcionamento:"));
        cardRestaurante.add(chkRestauranteAberto);

        // Card Motoboy
        JPanel cardMotoboy = new JPanel(new GridLayout(4, 2, 8, 6));
        cardMotoboy.add(new JLabel("CPF:"));
        cardMotoboy.add(txtCpfMotoboy);
        cardMotoboy.add(new JLabel("Frete mínimo (R$):"));
        cardMotoboy.add(txtFreteMinimo);
        cardMotoboy.add(new JLabel("Volume máximo de entrega:"));
        cardMotoboy.add(txtVolumeMaximo);
        cardMotoboy.add(new JLabel("Disponibilidade:"));
        cardMotoboy.add(chkMotoboyDisponivel);

        // Card Genérico
        JPanel cardGenerico = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cardGenerico.add(new JLabel("Este perfil não possui campos adicionais editáveis."));

        painelCamposEspecificos.add(cardCliente, CARD_CLIENTE);
        painelCamposEspecificos.add(cardRestaurante, CARD_RESTAURANTE);
        painelCamposEspecificos.add(cardMotoboy, CARD_MOTOBOY);
        painelCamposEspecificos.add(cardGenerico, CARD_GENERICO);
        return painelCamposEspecificos;
    }

    private JPanel criarBarraBotoesCadastro() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        barra.add(btnRestaurarCampos);
        barra.add(btnSalvarDados);
        return barra;
    }

    private JPanel criarAbaSegurancaERemocao() {
        JPanel painelSeguranca = new JPanel(new BorderLayout(10, 10));

        JPanel painelSenha = new JPanel(new GridLayout(3, 2, 8, 8));
        painelSenha.setBorder(BorderFactory.createTitledBorder("Alteração de Senha"));
        painelSenha.add(new JLabel("Senha atual:"));
        painelSenha.add(txtSenhaAtual);
        painelSenha.add(new JLabel("Nova senha:"));
        painelSenha.add(txtNovaSenha);
        painelSenha.add(new JLabel(""));
        JPanel alinhamentoBotaoSenha = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alinhamentoBotaoSenha.add(btnAlterarSenha);
        painelSenha.add(alinhamentoBotaoSenha);

        JPanel painelZonaPerigo = new JPanel(new BorderLayout(8, 8));
        painelZonaPerigo.setBorder(BorderFactory.createTitledBorder("Remoção Permanente de Conta"));
        JLabel avisoExclusao = new JLabel(
                "A exclusão remove permanentemente seu cadastro do RUFood (se não houver pedidos em andamento) e encerra sua sessão.");
        JPanel barraExclusao = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barraExclusao.add(btnRemoverConta);

        painelZonaPerigo.add(avisoExclusao, BorderLayout.CENTER);
        painelZonaPerigo.add(barraExclusao, BorderLayout.SOUTH);

        painelSeguranca.add(painelSenha, BorderLayout.NORTH);
        painelSeguranca.add(painelZonaPerigo, BorderLayout.SOUTH);
        return painelSeguranca;
    }

    private void registrarEventos() {
        btnVoltar.addActionListener(e -> {
            if (aoVoltarCallback != null) {
                aoVoltarCallback.run();
            }
        });
        btnSalvarDados.addActionListener(new SalvarAlteracoesListener());
        btnRestaurarCampos.addActionListener(new RestaurarCamposListener());
        btnAlterarSenha.addActionListener(new AlterarSenhaListener());
        btnRemoverConta.addActionListener(new RemoverContaListener());
    }

    private void preencherSecaoEspecificaPorPerfil(Usuario usuario) {
        if (usuario instanceof Cliente) {
            Cliente cliente = (Cliente) usuario;
            txtCpfCliente.setText(cliente.getCpf() != null ? cliente.getCpf() : "");
            txtSaldoCliente.setText(String.format(Locale.US, "R$ %.2f", cliente.getSaldo()));
            lblResumoExtraValor.setText(String.format(Locale.US, "Saldo: R$ %.2f", cliente.getSaldo()));
            cardLayoutEspecifico.show(painelCamposEspecificos, CARD_CLIENTE);
        } else if (usuario instanceof Restaurante) {
            Restaurante restaurante = (Restaurante) usuario;
            txtCnpjRestaurante.setText(restaurante.getCnpj() != null ? restaurante.getCnpj() : "");
            txtTipoComida.setText(restaurante.getTipoComida() != null ? restaurante.getTipoComida() : "");
            txtHoraAbertura.setText(Integer.toString(restaurante.getHoraAbertura()));
            txtHoraFechamento.setText(Integer.toString(restaurante.getHoraFechamento()));
            txtLimitePedidos.setText(Integer.toString(restaurante.getLimitePedidos()));
            chkRestauranteAberto.setSelected(restaurante.isAberto());

            lblResumoExtraValor.setText(String.format(
                    Locale.US, "Média: %.1f ★ | %s",
                    restaurante.calcularMediaAvaliacoes(),
                    restaurante.isAberto() ? "Aberto" : "Fechado"));
            cardLayoutEspecifico.show(painelCamposEspecificos, CARD_RESTAURANTE);
        } else if (usuario instanceof Motoboy) {
            Motoboy motoboy = (Motoboy) usuario;
            txtCpfMotoboy.setText(motoboy.getCpf() != null ? motoboy.getCpf() : "");
            txtFreteMinimo.setText(String.format(Locale.US, "%.2f", motoboy.getFreteMinimo()));
            txtVolumeMaximo.setText(Integer.toString(motoboy.getVolumeMaximo()));
            chkMotoboyDisponivel.setSelected(motoboy.isDisponivel());

            lblResumoExtraValor.setText(String.format(
                    Locale.US, "Média: %.1f ★ | %s",
                    motoboy.calcularMediaAvaliacoes(),
                    motoboy.isDisponivel() ? "Disponível" : "Indisponível"));
            cardLayoutEspecifico.show(painelCamposEspecificos, CARD_MOTOBOY);
        } else {
            lblResumoExtraValor.setText("");
            cardLayoutEspecifico.show(painelCamposEspecificos, CARD_GENERICO);
        }
    }

    private Endereco construirEnderecoDosCampos() throws ValidacaoException {
        int coordX = converterInteiroCampo(txtCoordenadaX.getText(), "Coordenada X");
        int coordY = converterInteiroCampo(txtCoordenadaY.getText(), "Coordenada Y");
        return new Endereco(coordX, coordY);
    }

    private int converterInteiroCampo(String textoBruto, String nomeCampo) throws ValidacaoException {
        if (textoBruto == null || textoBruto.trim().isEmpty()) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' é obrigatório.");
        }
        try {
            return Integer.parseInt(textoBruto.trim());
        } catch (NumberFormatException ex) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' deve conter um número inteiro válido.");
        }
    }

    private double converterDecimalCampo(String textoBruto, String nomeCampo) throws ValidacaoException {
        if (textoBruto == null || textoBruto.trim().isEmpty()) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' é obrigatório.");
        }
        try {
            String normalizado = textoBruto.trim().replace(',', '.');
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException ex) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' deve conter um valor numérico válido.");
        }
    }

    private void definirControlesHabilitados(boolean habilitado) {
        txtNome.setEditable(habilitado);
        txtEmail.setEditable(habilitado);
        txtCoordenadaX.setEditable(habilitado);
        txtCoordenadaY.setEditable(habilitado);

        txtCpfCliente.setEditable(habilitado);
        txtSaldoCliente.setEditable(false);

        txtCnpjRestaurante.setEditable(habilitado);
        txtTipoComida.setEditable(habilitado);
        txtHoraAbertura.setEditable(habilitado);
        txtHoraFechamento.setEditable(habilitado);
        txtLimitePedidos.setEditable(habilitado);
        chkRestauranteAberto.setEnabled(habilitado);

        txtCpfMotoboy.setEditable(habilitado);
        txtFreteMinimo.setEditable(habilitado);
        txtVolumeMaximo.setEditable(habilitado);
        chkMotoboyDisponivel.setEnabled(habilitado);

        txtSenhaAtual.setEditable(habilitado);
        txtNovaSenha.setEditable(habilitado);

        btnSalvarDados.setEnabled(habilitado);
        btnRestaurarCampos.setEnabled(habilitado);
        btnAlterarSenha.setEnabled(habilitado);
        btnRemoverConta.setEnabled(habilitado);
    }

    /**
     * Tratamento centralizado de exceções de domínio da hierarquia {@link RufoodException}.
     */
    private void executarComTratamento(AcaoNegocio acao) {
        try {
            acao.executar();
        } catch (ValidacaoException ex) {
            JOptionPane.showMessageDialog(
                    PainelGerenciamentoConta.this,
                    ex.getMessage(),
                    "Dados Inválidos",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RemocaoContaException ex) {
            JOptionPane.showMessageDialog(
                    PainelGerenciamentoConta.this,
                    ex.getMessage(),
                    "Exclusão Bloqueada",
                    JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(
                    PainelGerenciamentoConta.this,
                    ex.getMessage(),
                    "Erro de Persistência",
                    JOptionPane.ERROR_MESSAGE);
        } catch (RufoodException ex) {
            JOptionPane.showMessageDialog(
                    PainelGerenciamentoConta.this,
                    ex.getMessage(),
                    "Erro no RUFood",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private final class SalvarAlteracoesListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            executarComTratamento(() -> {
                Endereco novoEndereco = construirEnderecoDosCampos();
                String nome = txtNome.getText();
                String email = txtEmail.getText();
                Usuario atualizado;

                if (usuarioAtual instanceof Cliente) {
                    Cliente cliente = (Cliente) usuarioAtual;
                    atualizado = contaService.editarCliente(
                            cliente,
                            nome,
                            email,
                            novoEndereco,
                            txtCpfCliente.getText());
                } else if (usuarioAtual instanceof Restaurante) {
                    Restaurante restaurante = (Restaurante) usuarioAtual;
                    int horaAbertura = converterInteiroCampo(txtHoraAbertura.getText(), "Hora de abertura");
                    int horaFechamento = converterInteiroCampo(txtHoraFechamento.getText(), "Hora de fechamento");
                    int limitePedidos = converterInteiroCampo(txtLimitePedidos.getText(), "Limite de pedidos");
                    atualizado = contaService.editarRestaurante(
                            restaurante,
                            nome,
                            email,
                            novoEndereco,
                            txtCnpjRestaurante.getText(),
                            txtTipoComida.getText(),
                            horaAbertura,
                            horaFechamento,
                            chkRestauranteAberto.isSelected(),
                            limitePedidos);
                } else if (usuarioAtual instanceof Motoboy) {
                    Motoboy motoboy = (Motoboy) usuarioAtual;
                    double freteMinimo = converterDecimalCampo(txtFreteMinimo.getText(), "Frete mínimo");
                    int volumeMaximo = converterInteiroCampo(txtVolumeMaximo.getText(), "Volume máximo");
                    atualizado = contaService.editarMotoboy(
                            motoboy,
                            nome,
                            email,
                            novoEndereco,
                            txtCpfMotoboy.getText(),
                            freteMinimo,
                            volumeMaximo,
                            chkMotoboyDisponivel.isSelected());
                } else {
                    atualizado = contaService.editarDadosComuns(
                            usuarioAtual,
                            nome,
                            email,
                            novoEndereco);
                }

                carregarDadosUsuario(atualizado);
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        "Dados cadastrais atualizados com sucesso!",
                        "Conta Atualizada",
                        JOptionPane.INFORMATION_MESSAGE);
            });
        }
    }

    private final class RestaurarCamposListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            carregarDadosUsuario(usuarioAtual);
        }
    }

    private final class AlterarSenhaListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            executarComTratamento(() -> {
                String senhaAtual = new String(txtSenhaAtual.getPassword());
                String novaSenha = new String(txtNovaSenha.getPassword());
                contaService.alterarSenha(usuarioAtual, senhaAtual, novaSenha);

                txtSenhaAtual.setText("");
                txtNovaSenha.setText("");
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        "Senha alterada com sucesso!",
                        "Segurança da Conta",
                        JOptionPane.INFORMATION_MESSAGE);
            });
        }
    }

    private final class RemoverContaListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            int opcao = JOptionPane.showConfirmDialog(
                    PainelGerenciamentoConta.this,
                    "Deseja realmente excluir permanentemente a conta de '"
                            + usuarioAtual.getNome() + "'?\nEsta operação encerrará sua sessão.",
                    "Confirmar Remoção de Conta",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (opcao != JOptionPane.YES_OPTION) {
                return;
            }

            executarComTratamento(() -> {
                contaService.removerConta(usuarioAtual);
                definirControlesHabilitados(false);
                lblResumoExtraValor.setText("CONTA REMOVIDA — SESSÃO ENCERRADA");
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        "Sua conta foi excluída com sucesso e sua sessão foi encerrada.",
                        "Conta Removida",
                        JOptionPane.INFORMATION_MESSAGE);
                aoRemoverContaCallback.run();
            });
        }
    }
}
