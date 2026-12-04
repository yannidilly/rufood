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

import java.util.ArrayList;
import java.util.List;

import com.rufood.model.Usuario;
import com.rufood.service.AutenticacaoService;
import com.rufood.service.CadastroService;
import com.rufood.ui.JanelaPrincipal;
import com.rufood.ui.TelaLogin;

public class Main {
    public static void main(String[] args) {
        // A mesma lista é usada pelo login e pelo cadastro: quem se cadastra já consegue entrar.
        // Quando o repositório de usuários (PER-02) for integrado, a lista virá do arquivo.
        List<Usuario> usuarios = new ArrayList<>();
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);
        CadastroService cadastro = new CadastroService(usuarios);

        JanelaPrincipal janela = new JanelaPrincipal();
        janela.desenha();
        janela.mostrarTela(new TelaLogin(janela, autenticacao, cadastro));
    }
}
