package com.rufood;

import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Endereco;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.service.AutenticacaoService;
import com.rufood.service.CadastroService;
import com.rufood.ui.JanelaPrincipal;
import com.rufood.ui.TelaLogin;

public class Main {
    public static void main(String[] args) {
        boolean restauranteDemo = args.length == 1 && "--restaurante-demo".equals(args[0]);
        SwingUtilities.invokeLater(() -> abrirJanela(restauranteDemo));
    }

    private static void abrirJanela(boolean restauranteDemo) {
        JanelaPrincipal janela = new JanelaPrincipal();
        if (restauranteDemo) {
            try {
                Restaurante restaurante = new Restaurante("Restaurante de demonstração", "restaurante-demo@example.com",
                        "", new Endereco(2, 3), "11.222.333/0001-81", "Variada", 10, 22, true, 10);
                janela.desenha();
                janela.abrirAreaDoUsuario(restaurante);
            } catch (ValidacaoException e) {
                System.err.println("Erro ao inicializar restaurante de demonstração: " + e.getMessage());
            }
            return;
        }

        // A mesma lista é usada pelo login e pelo cadastro: quem se cadastra já consegue entrar.
        // Quando o repositório de usuários estiver ligado ao login, a lista virá do arquivo.
        List<Usuario> usuarios = new ArrayList<>();
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);
        CadastroService cadastro = new CadastroService(usuarios);
        janela.desenha();
        janela.mostrarTela(new TelaLogin(janela, autenticacao, cadastro));
    }
}
