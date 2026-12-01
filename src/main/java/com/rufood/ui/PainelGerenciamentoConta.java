/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.ui;

import com.rufood.exception.DadosInvalidosException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.UsuarioNaoEncontradoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.service.ContaService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;

/**
 * Painel gráfico reutilizável em Swing para gerenciamento da conta do usuário logado (GUI-06).
 * Estritamente desacoplado das regras de negócio: coleta dados, invoca {@link ContaService}
 * e apresenta feedback visual por meio de diálogos {@link JOptionPane}.
 * Utiliza exclusivamente Layout Managers padrão (proibido posicionamento absoluto).
 */
// TODO: Integrar este JPanel na janela principal do sistema [Membro responsável / GUI-01]
public final class PainelGerenciamentoConta extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient ContaService contaService;
    private final transient Runnable aoRemoverContaCallback;
    private transient Usuario usuarioAtual;

    private final JLabel lblIdValor = new JLabel();
    private final JLabel lblPerfilValor = new JLabel();
    private final JLabel lblResumoExtraValor = new JLabel();

    private final JTextField txtNome = new JTextField(22);
    private final JTextField txtLogin = new JTextField(18);
    private final JTextField txtTelefone = new JTextField(16);

    private final JTextField txtLogradouro = new JTextField(22);
    private final JTextField txtNumero = new JTextField(8);
    private final JTextField txtBairro = new JTextField(16);
    private final JTextField txtCoordenadaX = new JTextField(6);
    private final JTextField txtCoordenadaY = new JTextField(6);

    private final JTextField txtDocumentoEspecifico = new JTextField(18);
    private final JTextField txtCampoExtraPerfil = new JTextField(14);
    private final JLabel lblDocumentoEspecifico = new JLabel("Documento:");
    private final JLabel lblCampoExtraPerfil = new JLabel("Detalhe do Perfil:");

    private final JPasswordField txtSenhaAtual = new JPasswordField(18);
    private final JPasswordField txtNovaSenha = new JPasswordField(18);

    private final JButton btnSalvarDados = new JButton("Salvar Alterações");
    private final JButton btnRestaurarCampos = new JButton("Restaurar Dados");
    private final JButton btnAlterarSenha = new JButton("Atualizar Senha");
    private final JButton btnRemoverConta = new JButton("Excluir Minha Conta");

    public PainelGerenciamentoConta(Usuario usuarioLogado, ContaService contaService) {
        this(usuarioLogado, contaService, () -> { });
    }

    public PainelGerenciamentoConta(Usuario usuarioLogado,
                                    ContaService contaService,
                                    Runnable aoRemoverContaCallback) {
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

        lblIdValor.setText(usuario.getId());
        lblPerfilValor.setText(usuario.getPerfil());

        txtNome.setText(usuario.getNome());
        txtLogin.setText(usuario.getLogin());
        txtTelefone.setText(usuario.getTelefone());

        Endereco endereco = usuario.getEndereco();
        txtLogradouro.setText(endereco.getLogradouro());
        txtNumero.setText(endereco.getNumero());
        txtBairro.setText(endereco.getBairro());
        txtCoordenadaX.setText(Integer.toString(endereco.getCoordenadaX()));
        txtCoordenadaY.setText(Integer.toString(endereco.getCoordenadaY()));

        txtSenhaAtual.setText("");
        txtNovaSenha.setText("");

        preencherSecaoEspecificaPorPerfil(usuario);
    }

    private void montarEstruturaVisual() {
        JTabbedPane abas = new JTabbedPane();

        JPanel abaCadastro = new JPanel(new BorderLayout(8, 8));
        JPanel containerFormularios = new JPanel(new GridLayout(3, 1, 8, 8));
        containerFormularios.add(criarPainelDadosComuns());
        containerFormularios.add(criarPainelEndereco());
        containerFormularios.add(criarPainelDadosEspecificos());

        abaCadastro.add(new JScrollPane(containerFormularios), BorderLayout.CENTER);
        abaCadastro.add(criarBarraBotoesCadastro(), BorderLayout.SOUTH);

        abas.addTab("Dados Cadastrais", abaCadastro);
        abas.addTab("Segurança e Exclusão", criarAbaSegurancaERemocao());

        add(criarPainelCabecalhoResumo(), BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarPainelCabecalhoResumo() {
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
        return painelResumo;
    }

    private JPanel criarPainelDadosComuns() {
        JPanel painel = new JPanel(new GridLayout(3, 2, 8, 6));
        painel.setBorder(BorderFactory.createTitledBorder("Dados Pessoais / Cadastrais"));

        painel.add(new JLabel("Nome completo / Fantasia:"));
        painel.add(txtNome);

        painel.add(new JLabel("Login de acesso:"));
        painel.add(txtLogin);

        painel.add(new JLabel("Telefone:"));
        painel.add(txtTelefone);

        return painel;
    }

    private JPanel criarPainelEndereco() {
        JPanel painel = new JPanel(new GridLayout(5, 2, 8, 6));
        painel.setBorder(BorderFactory.createTitledBorder("Endereço e Coordenadas (km)"));

        painel.add(new JLabel("Logradouro:"));
        painel.add(txtLogradouro);

        painel.add(new JLabel("Número:"));
        painel.add(txtNumero);

        painel.add(new JLabel("Bairro:"));
        painel.add(txtBairro);

        painel.add(new JLabel("Coordenada X (inteiro em km):"));
        painel.add(txtCoordenadaX);

        painel.add(new JLabel("Coordenada Y (inteiro em km):"));
        painel.add(txtCoordenadaY);

        return painel;
    }

    private JPanel criarPainelDadosEspecificos() {
        JPanel painel = new JPanel(new GridLayout(2, 2, 8, 6));
        painel.setBorder(BorderFactory.createTitledBorder("Dados Específicos do Perfil"));

        painel.add(lblDocumentoEspecifico);
        painel.add(txtDocumentoEspecifico);

        painel.add(lblCampoExtraPerfil);
        painel.add(txtCampoExtraPerfil);

        return painel;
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
                "A exclusão remove permanentemente seu cadastro do RUFood e encerra sua sessão.");
        JPanel barraExclusao = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barraExclusao.add(btnRemoverConta);

        painelZonaPerigo.add(avisoExclusao, BorderLayout.CENTER);
        painelZonaPerigo.add(barraExclusao, BorderLayout.SOUTH);

        painelSeguranca.add(painelSenha, BorderLayout.NORTH);
        painelSeguranca.add(painelZonaPerigo, BorderLayout.SOUTH);
        return painelSeguranca;
    }

    private void registrarEventos() {
        btnSalvarDados.addActionListener(new SalvarAlteracoesListener());
        btnRestaurarCampos.addActionListener(new RestaurarCamposListener());
        btnAlterarSenha.addActionListener(new AlterarSenhaListener());
        btnRemoverConta.addActionListener(new RemoverContaListener());
    }

    private void preencherSecaoEspecificaPorPerfil(Usuario usuario) {
        if (usuario instanceof Cliente cliente) {
            lblDocumentoEspecifico.setText("CPF (somente números ou formatado):");
            txtDocumentoEspecifico.setText(cliente.getCpf());

            lblCampoExtraPerfil.setText("Saldo disponível (somente leitura):");
            txtCampoExtraPerfil.setText("R$ " + cliente.getSaldo());
            txtCampoExtraPerfil.setEditable(false);

            lblResumoExtraValor.setText("Saldo: R$ " + cliente.getSaldo());
        } else if (usuario instanceof Restaurante restaurante) {
            lblDocumentoEspecifico.setText("CNPJ:");
            txtDocumentoEspecifico.setText(restaurante.getCnpj());

            lblCampoExtraPerfil.setText("Limite de pedidos simultâneos:");
            txtCampoExtraPerfil.setText(Integer.toString(restaurante.getLimitePedidosSimultaneos()));
            txtCampoExtraPerfil.setEditable(true);

            lblResumoExtraValor.setText(String.format(
                    Locale.US, "Média: %.1f ★ | %s",
                    restaurante.calcularMediaAvaliacoes(),
                    restaurante.isAberto() ? "Aberto" : "Fechado"));
        } else if (usuario instanceof Motoboy motoboy) {
            lblDocumentoEspecifico.setText("CPF:");
            txtDocumentoEspecifico.setText(motoboy.getCpf());

            lblCampoExtraPerfil.setText("Placa do veículo:");
            txtCampoExtraPerfil.setText(motoboy.getPlacaVeiculo());
            txtCampoExtraPerfil.setEditable(true);

            lblResumoExtraValor.setText(String.format(
                    Locale.US, "Média: %.1f ★ | Gorjetas: R$ %s",
                    motoboy.calcularMediaAvaliacoes(),
                    motoboy.getSaldoGorjetas()));
        } else {
            lblDocumentoEspecifico.setText("Informação adicional:");
            txtDocumentoEspecifico.setText("-");
            txtDocumentoEspecifico.setEditable(false);

            lblCampoExtraPerfil.setText("Complemento:");
            txtCampoExtraPerfil.setText("-");
            txtCampoExtraPerfil.setEditable(false);

            lblResumoExtraValor.setText("");
        }
    }

    private Endereco construirEnderecoDosCampos() throws DadosInvalidosException {
        int coordX = converterInteiroCampo(txtCoordenadaX.getText(), "Coordenada X");
        int coordY = converterInteiroCampo(txtCoordenadaY.getText(), "Coordenada Y");
        return new Endereco(
                txtLogradouro.getText(),
                txtNumero.getText(),
                txtBairro.getText(),
                coordX,
                coordY);
    }

    private int converterInteiroCampo(String textoBruto, String nomeCampo)
            throws DadosInvalidosException {
        if (textoBruto == null || textoBruto.trim().isEmpty()) {
            throw new DadosInvalidosException("O campo '" + nomeCampo + "' deve ser preenchido.");
        }
        try {
            return Integer.parseInt(textoBruto.trim());
        } catch (NumberFormatException ex) {
            throw new DadosInvalidosException(
                    "O campo '" + nomeCampo + "' deve conter um número inteiro válido.", ex);
        }
    }

    private void definirControlesHabilitados(boolean habilitado) {
        txtNome.setEditable(habilitado);
        txtLogin.setEditable(habilitado);
        txtTelefone.setEditable(habilitado);
        txtLogradouro.setEditable(habilitado);
        txtNumero.setEditable(habilitado);
        txtBairro.setEditable(habilitado);
        txtCoordenadaX.setEditable(habilitado);
        txtCoordenadaY.setEditable(habilitado);
        txtDocumentoEspecifico.setEditable(habilitado);
        txtCampoExtraPerfil.setEditable(habilitado);
        txtSenhaAtual.setEditable(habilitado);
        txtNovaSenha.setEditable(habilitado);

        btnSalvarDados.setEnabled(habilitado);
        btnRestaurarCampos.setEnabled(habilitado);
        btnAlterarSenha.setEnabled(habilitado);
        btnRemoverConta.setEnabled(habilitado);
    }

    private final class SalvarAlteracoesListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evento) {
            try {
                Endereco novoEndereco = construirEnderecoDosCampos();
                String nome = txtNome.getText();
                String login = txtLogin.getText();
                String telefone = txtTelefone.getText();
                Usuario atualizado;

                if (usuarioAtual instanceof Cliente) {
                    atualizado = contaService.editarCliente(
                            usuarioAtual.getId(),
                            nome,
                            login,
                            telefone,
                            novoEndereco,
                            txtDocumentoEspecifico.getText());
                } else if (usuarioAtual instanceof Restaurante) {
                    int novoLimite = converterInteiroCampo(
                            txtCampoExtraPerfil.getText(), "Limite de pedidos simultâneos");
                    atualizado = contaService.editarRestaurante(
                            usuarioAtual.getId(),
                            nome,
                            login,
                            telefone,
                            novoEndereco,
                            txtDocumentoEspecifico.getText(),
                            novoLimite);
                } else if (usuarioAtual instanceof Motoboy) {
                    atualizado = contaService.editarMotoboy(
                            usuarioAtual.getId(),
                            nome,
                            login,
                            telefone,
                            novoEndereco,
                            txtDocumentoEspecifico.getText(),
                            txtCampoExtraPerfil.getText());
                } else {
                    atualizado = contaService.editarDadosComuns(
                            usuarioAtual.getId(),
                            nome,
                            login,
                            telefone,
                            novoEndereco);
                }

                carregarDadosUsuario(atualizado);
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        "Dados cadastrais atualizados com sucesso!",
                        "Conta Atualizada",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (DadosInvalidosException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Dados Inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (UsuarioNaoEncontradoException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Usuário Não Encontrado",
                        JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Erro de Validação",
                        JOptionPane.WARNING_MESSAGE);
            }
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
            try {
                String senhaAtual = new String(txtSenhaAtual.getPassword());
                String novaSenha = new String(txtNovaSenha.getPassword());
                contaService.alterarSenha(usuarioAtual.getId(), senhaAtual, novaSenha);

                txtSenhaAtual.setText("");
                txtNovaSenha.setText("");
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        "Senha alterada com sucesso!",
                        "Segurança da Conta",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (DadosInvalidosException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Falha na Alteração de Senha",
                        JOptionPane.WARNING_MESSAGE);
            } catch (UsuarioNaoEncontradoException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Usuário Não Encontrado",
                        JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Erro de Pré-condição",
                        JOptionPane.WARNING_MESSAGE);
            }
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

            try {
                contaService.removerConta(usuarioAtual.getId());
                definirControlesHabilitados(false);
                lblResumoExtraValor.setText("CONTA REMOVIDA — SESSÃO ENCERRADA");
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        "Sua conta foi excluída com sucesso e sua sessão foi encerrada.",
                        "Conta Removida",
                        JOptionPane.INFORMATION_MESSAGE);
                aoRemoverContaCallback.run();
            } catch (RemocaoContaException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Exclusão Bloqueada",
                        JOptionPane.WARNING_MESSAGE);
            } catch (UsuarioNaoEncontradoException ex) {
                JOptionPane.showMessageDialog(
                        PainelGerenciamentoConta.this,
                        ex.getMessage(),
                        "Usuário Não Encontrado",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
