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

import java.util.Optional;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Usuario;

/**
 * Controle temporário da sessão do usuário autenticado.
 */
// TODO [PLACEHOLDER - Aguardando CON-02]: substituir ou integrar pelo gerenciador de sessão oficial do módulo de login
public class GerenciadorSessao {

    private Usuario usuarioLogado;

    public void iniciarSessao(Usuario usuario) throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("O usuário para início de sessão é obrigatório.");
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
