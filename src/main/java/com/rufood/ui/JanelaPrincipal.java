package com.rufood.ui;
import com.rufood.model.Restaurante;
import com.rufood.model.Cliente;
import com.rufood.model.Motoboy;
import com.rufood.model.Usuario;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class JanelaPrincipal {
    private JFrame janela;
    private final int LARGURA = 900;
    private final int ALTURA = 600;

    // Cria e configura a janela principal do sistema
    public void desenha() {
        janela = new JFrame("RUFood");
        janela.setSize(LARGURA, ALTURA);
        janela.setMinimumSize(new Dimension(LARGURA, ALTURA));
        janela.setLocationRelativeTo(null);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   
        janela.setLayout(new BorderLayout());                     
        janela.setVisible(true);                                  
    }

    // Troca a tela que aparece dentro da janela
    public void mostrarTela(JPanel tela) {
        janela.getContentPane().removeAll();                      
        janela.getContentPane().add(tela, BorderLayout.CENTER);   
        janela.pack();                                            
    }

    //navegacao por perfil
    public void abrirAreaDoUsuario(Usuario usuario){
        if (usuario instanceof Restaurante restaurante) {
            mostrarTela(new PainelRestaurante(restaurante));
            return;
        }
        if (usuario instanceof Cliente cliente) {
            mostrarTela(new PainelCliente(cliente));
            return;
        }
        JPanel painel = new JPanel();

        if(usuario instanceof Motoboy ){
            painel.add(new JLabel("Área do Motoboy"));
        }
        painel.add(new JLabel(usuario.descreverPerfil()));
        mostrarTela(painel);
    }
}