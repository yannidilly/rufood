package com.rufood.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.rufood.controller.AlterarPerfilListener;
import com.rufood.controller.CadastrarContaListener;
import com.rufood.controller.VoltarLoginListener;
import com.rufood.exception.RufoodException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Endereco;
import com.rufood.service.AutenticacaoService;
import com.rufood.service.CadastroService;

// Tela de criação de conta (GUI-02). Só monta o formulário e repassa os dados
// para o CadastroService (CON-01), que faz as validações.
@SuppressWarnings("serial")
public final class TelaCadastro extends JPanel {

    private static final int CLIENTE = 0;
    private static final int RESTAURANTE = 1;
    private static final int MOTOBOY = 2;

    private JanelaPrincipal janela;
    private AutenticacaoService autenticacao;
    private CadastroService cadastro;

    private JComboBox<String> cbPerfil;
    private JTextField tfNome;
    private JTextField tfEmail;
    private JPasswordField pfSenha;
    private JTextField tfX;
    private JTextField tfY;
    private JTextField tfDocumento;
    private JTextField tfTipoComida;
    private JTextField tfHoraAbertura;
    private JTextField tfHoraFechamento;
    private JTextField tfLimitePedidos;
    private JTextField tfFreteMinimo;
    private JTextField tfVolumeMaximo;

    public TelaCadastro(JanelaPrincipal janela, AutenticacaoService autenticacao, CadastroService cadastro) {
        this.janela = janela;
        this.autenticacao = autenticacao;
        this.cadastro = cadastro;
        desenha();
    }

    private void desenha() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Criar conta"));

        String[] perfis = { "Cliente", "Restaurante", "Motoboy" };
        cbPerfil = new JComboBox<>(perfis);
        cbPerfil.addItemListener(new AlterarPerfilListener(this));

        tfNome = new JTextField(20);
        tfEmail = new JTextField(20);
        pfSenha = new JPasswordField(20);
        tfX = new JTextField(5);
        tfY = new JTextField(5);
        tfDocumento = new JTextField(20);
        tfTipoComida = new JTextField(20);
        tfHoraAbertura = new JTextField(5);
        tfHoraFechamento = new JTextField(5);
        tfLimitePedidos = new JTextField(5);
        tfFreteMinimo = new JTextField(5);
        tfVolumeMaximo = new JTextField(5);

        // Formulário em duas colunas: rótulo | campo
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Perfil"));
        formulario.add(cbPerfil);
        formulario.add(new JLabel("Nome"));
        formulario.add(tfNome);
        formulario.add(new JLabel("E-mail"));
        formulario.add(tfEmail);
        formulario.add(new JLabel("Senha"));
        formulario.add(pfSenha);
        formulario.add(new JLabel("Endereço X (km)"));
        formulario.add(tfX);
        formulario.add(new JLabel("Endereço Y (km)"));
        formulario.add(tfY);
        formulario.add(new JLabel("CPF (cliente/motoboy) ou CNPJ (restaurante)"));
        formulario.add(tfDocumento);
        formulario.add(new JLabel("Tipo de comida (restaurante)"));
        formulario.add(tfTipoComida);
        formulario.add(new JLabel("Hora de abertura (restaurante)"));
        formulario.add(tfHoraAbertura);
        formulario.add(new JLabel("Hora de fechamento (restaurante)"));
        formulario.add(tfHoraFechamento);
        formulario.add(new JLabel("Limite de pedidos (restaurante)"));
        formulario.add(tfLimitePedidos);
        formulario.add(new JLabel("Frete mínimo (motoboy)"));
        formulario.add(tfFreteMinimo);
        formulario.add(new JLabel("Volume máximo (motoboy)"));
        formulario.add(tfVolumeMaximo);
        add(formulario, BorderLayout.CENTER);

        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.addActionListener(new CadastrarContaListener(this));
        JButton btnVoltar = new JButton("Voltar");
        btnVoltar.addActionListener(new VoltarLoginListener(this));

        JPanel botoes = new JPanel();
        botoes.add(btnCadastrar);
        botoes.add(btnVoltar);
        add(botoes, BorderLayout.SOUTH);

        atualizarCampos();
    }

    // Habilita só os campos do perfil escolhido (chamado quando o perfil muda)
    public void atualizarCampos() {
        int perfil = cbPerfil.getSelectedIndex();
        boolean restaurante = perfil == RESTAURANTE;
        boolean motoboy = perfil == MOTOBOY;

        tfTipoComida.setEnabled(restaurante);
        tfHoraAbertura.setEnabled(restaurante);
        tfHoraFechamento.setEnabled(restaurante);
        tfLimitePedidos.setEnabled(restaurante);
        tfFreteMinimo.setEnabled(motoboy);
        tfVolumeMaximo.setEnabled(motoboy);
    }

    // Lê os campos e chama o cadastro do perfil escolhido
    public void cadastrar() {
        try {
            String nome = tfNome.getText();
            String email = tfEmail.getText();
            String senha = new String(pfSenha.getPassword());
            String documento = tfDocumento.getText();
            Endereco endereco = new Endereco(lerInteiro(tfX, "Endereço X"), lerInteiro(tfY, "Endereço Y"));

            int perfil = cbPerfil.getSelectedIndex();
            if (perfil == CLIENTE) {
                cadastro.cadastrarCliente(nome, email, senha, endereco, documento);
            } else if (perfil == RESTAURANTE) {
                cadastro.cadastrarRestaurante(nome, email, senha, endereco, documento, tfTipoComida.getText(),
                        lerInteiro(tfHoraAbertura, "Hora de abertura"),
                        lerInteiro(tfHoraFechamento, "Hora de fechamento"),
                        lerInteiro(tfLimitePedidos, "Limite de pedidos"));
            } else {
                cadastro.cadastrarMotoboy(nome, email, senha, endereco, documento,
                        lerDecimal(tfFreteMinimo, "Frete mínimo"),
                        lerInteiro(tfVolumeMaximo, "Volume máximo"));
            }

            JOptionPane.showMessageDialog(this, "Conta criada com sucesso! Faça login para entrar.");
            voltarParaLogin();
        } catch (RufoodException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public void voltarParaLogin() {
        janela.mostrarTela(new TelaLogin(janela, autenticacao, cadastro));
    }

    // Converte o texto do campo em int; se não for número, vira uma ValidacaoException com mensagem clara
    private int lerInteiro(JTextField campo, String nomeCampo) throws ValidacaoException {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo " + nomeCampo + " deve ser um número inteiro.");
        }
    }

    // Converte o texto do campo em double (aceita vírgula ou ponto)
    private double lerDecimal(JTextField campo, String nomeCampo) throws ValidacaoException {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo " + nomeCampo + " deve ser um número.");
        }
    }
}
