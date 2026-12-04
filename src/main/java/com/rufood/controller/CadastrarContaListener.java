package com.rufood.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.rufood.ui.TelaCadastro;

// Botão "Cadastrar" da TelaCadastro
public class CadastrarContaListener implements ActionListener {

    private TelaCadastro tela;

    public CadastrarContaListener(TelaCadastro tela) {
        this.tela = tela;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        tela.cadastrar();
    }
}
