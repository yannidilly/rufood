package com.rufood.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.rufood.controller.AbrirCadastroListener;
import com.rufood.controller.EntrarListener;
import com.rufood.exception.RufoodException;
import com.rufood.model.Usuario;
import com.rufood.service.AutenticacaoService;
import com.rufood.service.CadastroService;

@SuppressWarnings("serial")
public final class TelaLogin extends JPanel {

    private JanelaPrincipal janela;
    private AutenticacaoService autenticacao;
    private CadastroService cadastro;

    private JTextField tfEmail;
    private JPasswordField pfSenha;

    public TelaLogin(JanelaPrincipal janela, AutenticacaoService autenticacao, CadastroService cadastro) {
        this.janela = janela;
        this.autenticacao = autenticacao;
        this.cadastro = cadastro;
        desenha();
    }

    private void desenha() {
        setLayout(new GridBagLayout());
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBorder(BorderFactory.createTitledBorder("Entrar no RUFood"));
        painel.add(criarFormulario(), BorderLayout.CENTER);
        painel.add(criarBotoes(), BorderLayout.SOUTH);
        add(painel);
    }

    private JPanel criarFormulario() {

        tfEmail = new JTextField(26);
        pfSenha = new JPasswordField(26);

        JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 5));
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 20, 0, 20));
        formulario.add(new JLabel("E-mail"));
        formulario.add(tfEmail);
        formulario.add(new JLabel("Senha"));
        formulario.add(pfSenha);
        return formulario;
    }

    private JPanel criarBotoes() {

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.addActionListener(new EntrarListener(this));
        JButton btnCriarConta = new JButton("Criar conta");
        btnCriarConta.addActionListener(new AbrirCadastroListener(this));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        botoes.setBorder(BorderFactory.createEmptyBorder(0, 20, 14, 20));
        botoes.add(btnEntrar);
        botoes.add(btnCriarConta);
        return botoes;
    }

    // Botão "Entrar": autentica e abre a área do perfil do usuário
    public void entrar() {
        try {
            String email = tfEmail.getText();
            String senha = new String(pfSenha.getPassword());
            Usuario usuario = autenticacao.entrar(email, senha);
            janela.abrirAreaDoUsuario(usuario);
        } catch (RufoodException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Botão "Criar conta": troca para a tela de cadastro
    public void abrirCadastro() {
        janela.mostrarTela(new TelaCadastro(janela, autenticacao, cadastro));
    }
}
