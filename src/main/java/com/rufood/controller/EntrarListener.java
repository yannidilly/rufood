package com.rufood.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.rufood.ui.TelaLogin;

// Botão "Entrar" da TelaLogin
public class EntrarListener implements ActionListener {

    private TelaLogin tela;

    public EntrarListener(TelaLogin tela) {
        this.tela = tela;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        tela.entrar();
    }
}
