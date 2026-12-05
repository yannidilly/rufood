package com.rufood;

import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Restaurante;
import com.rufood.ui.JanelaPrincipal;

public class Main {
    public static void main(String[] args) {
       JanelaPrincipal teste = new JanelaPrincipal();
       teste.desenha();
       if (args.length == 1 && "--restaurante-demo".equals(args[0])) {
           Restaurante restaurante = new Restaurante("Restaurante de demonstração", "restaurante-demo@example.com",
                   "", new Endereco(2, 3), "00000000000000", "Variada", 10, 22, true, 10);
           teste.abrirAreaDoUsuario(restaurante);
           return;
       }

       // Cliente de teste, só para ver a navegação funcionando
       Cliente cliente = new Cliente("Ana", "ana@email.com", "123", new Endereco(2, 3), "529.982.247-25", 50.0);
       teste.abrirAreaDoUsuario(cliente);
    }
}