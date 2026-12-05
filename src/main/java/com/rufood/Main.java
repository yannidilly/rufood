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
    public static void main(String[] args) {
        JanelaPrincipal teste = new JanelaPrincipal();
        teste.desenha();
        UsuarioRepositorio repositorio = new UsuarioRepositorio();

        carregarUsuarios(repositorio);
        Restaurante restaurante = new Restaurante("Restaurante de demonstração", "restaurante-demo@example.com",
                "", new Endereco(2, 3), "00000000000000", "Variada", 10, 22, true, 10);
        teste.abrirAreaDoUsuario(restaurante);


        // Cliente de teste carregado do arquivo se já existir (para manter o saldo e evitar id repetido)
        Cliente cliente = carregarOuCriarCliente(repositorio);
        teste.abrirAreaDoUsuario(cliente);
    }

    static Cliente carregarOuCriarCliente(UsuarioRepositorio repositorio) {
        List<Usuario> usuarios = carregarUsuarios(repositorio);
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Cliente cliente
                    && usuario.getEmail() != null
                    && usuario.getEmail().trim().equalsIgnoreCase("ana@email.com")) {
                return cliente;
            }
        }
        return new Cliente("Ana", "ana@email.com", "123", new Endereco(2, 3), "529.982.247-25", 50.0);
    }

    private static List<Usuario> carregarUsuarios(UsuarioRepositorio repositorio) {
        try {
            return repositorio.listar();
        } catch (PersistenciaException e) {
            System.out.println("Aviso: não foi possível carregar usuários (" + e.getMessage() + ")");
            return List.of();
        }
    }
}