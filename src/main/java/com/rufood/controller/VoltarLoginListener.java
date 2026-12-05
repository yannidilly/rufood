package com.rufood.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.rufood.ui.TelaCadastro;

// Botão "Voltar" da TelaCadastro
public class VoltarLoginListener implements ActionListener {

    private TelaCadastro tela;

    public VoltarLoginListener(TelaCadastro tela) {
        this.tela = tela;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        tela.voltarParaLogin();
    }
}
