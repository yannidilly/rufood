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

import javax.swing.SwingUtilities;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Endereco;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.UsuarioRepositorio;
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

        UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio();
        List<Usuario> usuarios = new ArrayList<>();
        try {
            usuarios.addAll(usuarioRepositorio.listar());
            AvaliacaoRepositorio.vincular(new AvaliacaoRepositorio().carregar(), usuarios);
        } catch (PersistenciaException e) {
            System.err.println("Erro ao carregar usuários: " + e.getMessage());
        }
        try {
            // Devolve a cada restaurante e motoboy as avaliações recebidas (a média volta a aparecer após reiniciar)
            AvaliacaoRepositorio.vincular(new AvaliacaoRepositorio().carregar(), usuarios);
        } catch (PersistenciaException e) {
            System.err.println("Erro ao carregar avaliações: " + e.getMessage());
        }
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);
        CadastroService cadastro = new CadastroService(usuarios, usuarioRepositorio);
        janela.configurarFluxoLogin(autenticacao, cadastro);
        janela.desenha();
        janela.mostrarTela(new TelaLogin(janela, autenticacao, cadastro));
    }
}
