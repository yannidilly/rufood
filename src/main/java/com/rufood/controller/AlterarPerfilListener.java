package com.rufood.controller;

import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import com.rufood.ui.TelaCadastro;

// Troca de perfil na caixa de seleção da TelaCadastro (ItemListener, slide 74)
public class AlterarPerfilListener implements ItemListener {

    private TelaCadastro tela;

    public AlterarPerfilListener(TelaCadastro tela) {
        this.tela = tela;
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        tela.atualizarCampos();
    }
}
