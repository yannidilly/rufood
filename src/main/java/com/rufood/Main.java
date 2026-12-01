/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood;

import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.ui.JanelaPrincipal;

public class Main {

    public static void main(String[] args) {
       JanelaPrincipal teste = new JanelaPrincipal();
       teste.desenha();

       // Cliente de teste, só para ver a navegação funcionando
       Cliente cliente = new Cliente("Ana", "ana@email.com", "123", new Endereco(2, 3), "529.982.247-25", 50.0);
       teste.abrirAreaDoUsuario(cliente);
    }
}
