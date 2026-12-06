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
package com.rufood.service;

import java.util.Iterator;
import java.util.List;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Usuario;

public class AutenticacaoService {
    private List<Usuario> usuarios;
    private Usuario usuarioLogado;

    public AutenticacaoService(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public void sair() {
        usuarioLogado = null;
    }

    public void removerUsuario(int idUsuario) {
        if (usuarioLogado != null && usuarioLogado.getId() == idUsuario) {
            usuarioLogado = null;
        }
        if (usuarios == null) {
            return;
        }
        try {
            Iterator<Usuario> it = usuarios.iterator();
            while (it.hasNext()) {
                Usuario u = it.next();
                if (u != null && u.getId() == idUsuario) {
                    it.remove();
                }
            }
        } catch (UnsupportedOperationException e) {
            // Caso a lista fornecida seja imutável (ex.: testes com List.of), substitui por cópia filtrada.
            java.util.List<Usuario> filtrados = new java.util.ArrayList<>();
            for (Usuario u : usuarios) {
                if (u != null && u.getId() != idUsuario) {
                    filtrados.add(u);
                }
            }
            this.usuarios = filtrados;
        }
    }

    public Usuario entrar(String email, String senha) throws ValidacaoException {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getSenha().equals(senha)) {
                usuarioLogado = u;
                return u;
            }
        }
        throw new ValidacaoException("E-mail ou senha incorretos.");
    }
}