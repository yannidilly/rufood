package com.rufood.ui;

import java.awt.BorderLayout;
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
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Entrar no RUFood"));

        tfEmail = new JTextField(20);
        pfSenha = new JPasswordField(20);

        // Formulário em duas colunas: rótulo | campo
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("E-mail"));
        formulario.add(tfEmail);
        formulario.add(new JLabel("Senha"));
        formulario.add(pfSenha);
        add(formulario, BorderLayout.CENTER);

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.addActionListener(new EntrarListener(this));
        JButton btnCriarConta = new JButton("Criar conta");
        btnCriarConta.addActionListener(new AbrirCadastroListener(this));

        JPanel botoes = new JPanel();
        botoes.add(btnEntrar);
        botoes.add(btnCriarConta);
        add(botoes, BorderLayout.SOUTH);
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
