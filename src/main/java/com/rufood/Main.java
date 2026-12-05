package com.rufood;

import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.ui.JanelaPrincipal;

public class Main {
    private static final String EMAIL_CLIENTE_DEMO = "ana@email.com";
    private static final String EMAIL_RESTAURANTE_DEMO = "restaurante-demo@example.com";

    public static void main(String[] args) {
        JanelaPrincipal teste = new JanelaPrincipal();
        teste.desenha();
        UsuarioRepositorio repositorio = new UsuarioRepositorio();

        if (args.length == 1 && "--restaurante-demo".equals(args[0])) {
            Restaurante restaurante = carregarOuCriarRestauranteDemo(repositorio);
            teste.abrirAreaDoUsuario(restaurante);
            return;
        }

        // Cliente de teste carregado após o repositório para preservar saldo e evitar colisão de ID
        Cliente cliente = carregarOuCriarClienteDemo(repositorio);
        teste.abrirAreaDoUsuario(cliente);
    }

    static Cliente carregarOuCriarClienteDemo(UsuarioRepositorio repositorio) {
        Cliente existente = buscarPorEmail(repositorio, EMAIL_CLIENTE_DEMO, Cliente.class);
        if (existente != null) {
            return existente;
        }
        return new Cliente("Ana", EMAIL_CLIENTE_DEMO, "123", new Endereco(2, 3), "529.982.247-25", 50.0);
    }

    static Restaurante carregarOuCriarRestauranteDemo(UsuarioRepositorio repositorio) {
        Restaurante existente = buscarPorEmail(repositorio, EMAIL_RESTAURANTE_DEMO, Restaurante.class);
        if (existente != null) {
            return existente;
        }
        return new Restaurante("Restaurante de demonstração", EMAIL_RESTAURANTE_DEMO,
                "", new Endereco(2, 3), "00000000000000", "Variada", 10, 22, true, 10);
    }

    private static <T extends Usuario> T buscarPorEmail(
            UsuarioRepositorio repositorio, String emailAlvo, Class<T> tipo) {
        try {
            List<Usuario> usuarios = repositorio.listar();
            for (Usuario usuario : usuarios) {
                if (tipo.isInstance(usuario)
                        && usuario.getEmail() != null
                        && usuario.getEmail().trim().equalsIgnoreCase(emailAlvo)) {
                    return tipo.cast(usuario);
                }
            }
        } catch (PersistenciaException e) {
            System.err.println("Aviso: não foi possível carregar usuários (" + e.getMessage() + ")");
        }
        return null;
    }
}