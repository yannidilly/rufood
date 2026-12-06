package com.rufood.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.CardLayout;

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
    private JLabel rotuloDocumento;
    private JPanel camposPerfil;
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
        setLayout(new GridBagLayout());
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBorder(BorderFactory.createTitledBorder("Criar conta"));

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
        rotuloDocumento = new JLabel("CPF");
        formulario.add(rotuloDocumento);
        formulario.add(tfDocumento);
        camposPerfil = new JPanel(new CardLayout());
        camposPerfil.add(new JPanel(), "Cliente");

        JPanel camposRestaurante = new JPanel(new GridLayout(0, 2, 5, 5));
        camposRestaurante.add(new JLabel("Categoria do restaurante"));
        camposRestaurante.add(tfTipoComida);
        camposRestaurante.add(new JLabel("Hora de abertura (0 a 23)"));
        camposRestaurante.add(tfHoraAbertura);
        camposRestaurante.add(new JLabel("Hora de fechamento (0 a 23)"));
        camposRestaurante.add(tfHoraFechamento);
        camposRestaurante.add(new JLabel("Máximo de pedidos em preparo ao mesmo tempo"));
        camposRestaurante.add(tfLimitePedidos);
        camposPerfil.add(camposRestaurante, "Restaurante");

        JPanel camposMotoboy = new JPanel(new GridLayout(0, 2, 5, 5));
        camposMotoboy.add(new JLabel("Frete mínimo"));
        camposMotoboy.add(tfFreteMinimo);
        camposMotoboy.add(new JLabel("Volume máximo"));
        camposMotoboy.add(tfVolumeMaximo);
        JPanel blocoMotoboy = new JPanel(new BorderLayout());
        blocoMotoboy.add(camposMotoboy, BorderLayout.NORTH);
        camposPerfil.add(blocoMotoboy, "Motoboy");

        JPanel campos = new JPanel(new BorderLayout(0, 5));
        campos.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));
        campos.add(formulario, BorderLayout.NORTH);
        campos.add(camposPerfil, BorderLayout.CENTER);
        painel.add(campos, BorderLayout.CENTER);

        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.addActionListener(new CadastrarContaListener(this));
        JButton btnVoltar = new JButton("Voltar");
        btnVoltar.addActionListener(new VoltarLoginListener(this));

        JPanel botoes = new JPanel();
        botoes.add(btnCadastrar);
        botoes.add(btnVoltar);
        painel.add(botoes, BorderLayout.SOUTH);
        add(painel);

        atualizarCampos();
    }

    // Mostra só os campos do perfil escolhido
    public void atualizarCampos() {
        rotuloDocumento.setText(cbPerfil.getSelectedIndex() == RESTAURANTE ? "CNPJ" : "CPF");
        CardLayout layout = (CardLayout) camposPerfil.getLayout();
        layout.show(camposPerfil, (String) cbPerfil.getSelectedItem());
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
                        lerHora(tfHoraAbertura),
                        lerHora(tfHoraFechamento),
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

    static int lerHora(JTextField campo) throws ValidacaoException {
        String texto = campo.getText().trim();
        if (texto.matches("[0-9]{1,2}")) {
            int hora = Integer.parseInt(texto);
            if (hora <= 23) {
                return hora;
            }
        }
        throw new ValidacaoException("Informe uma hora inteira de 0 a 23, por exemplo 22.");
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
