/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.service;

import com.rufood.model.Usuario;

import java.util.Optional;

/**
 * Contrato de gerenciamento da sessão do usuário autenticado.
 * Evita estado estático mutável global, facilitando testes automatizados isolados.
 */
// TODO: Substituir pela implementação real do [Membro responsável / CON-02] na integração de autenticação
public class GerenciadorSessao {

    private Usuario usuarioLogado;

    public void iniciarSessao(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("O usuário para início de sessão não pode ser nulo.");
        }
        this.usuarioLogado = usuario;
    }

    public void encerrarSessao() {
        this.usuarioLogado = null;
    }

    public Optional<Usuario> getUsuarioLogado() {
        return Optional.ofNullable(usuarioLogado);
    }

    public boolean possuiSessaoAtiva() {
        return usuarioLogado != null;
    }
}
