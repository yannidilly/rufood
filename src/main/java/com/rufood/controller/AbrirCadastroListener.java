package com.rufood.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.rufood.ui.TelaLogin;

// Botão "Criar conta" da TelaLogin
public class AbrirCadastroListener implements ActionListener {

    private TelaLogin tela;

    public AbrirCadastroListener(TelaLogin tela) {
        this.tela = tela;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        tela.abrirCadastro();
    }
}
