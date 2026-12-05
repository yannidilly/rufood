package com.rufood.service;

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