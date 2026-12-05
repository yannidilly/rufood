/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
package com.rufood;

import com.rufood.exception.ValidacaoException;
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
       try {
           Cliente cliente = new Cliente("Ana", "ana@email.com", "123", new Endereco(2, 3), "529.982.247-25", 50.0);
           teste.abrirAreaDoUsuario(cliente);
       } catch (ValidacaoException e) {
           System.err.println("Erro ao inicializar cliente de teste: " + e.getMessage());
       }
    }
}