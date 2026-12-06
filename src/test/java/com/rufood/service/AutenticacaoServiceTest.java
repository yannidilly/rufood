package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Usuario;

// Testes do CON-02. Sem lambda: casos de erro com try/catch + fail().
class AutenticacaoServiceTest {

    private Cliente criarCliente() throws Exception {
        return new Cliente(1, "Ana", "ana@email.com", "123", new Endereco(2, 3), "52998224725", 0.0);
    }

    @Test
    void loginCorretoDevolveOUsuarioEGuardaComoLogado() throws Exception {
        Cliente ana = criarCliente();
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(ana);
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);

        Usuario logado = autenticacao.entrar("ana@email.com", "123");

        assertSame(ana, logado);
        assertSame(ana, autenticacao.getUsuarioLogado());
    }

    @Test
    void emailComMaiusculasTambemEntra() throws Exception {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(criarCliente());
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);

        Usuario logado = autenticacao.entrar("Ana@Email.com", "123");

        assertEquals("Ana", logado.getNome());
    }

    @Test
    void senhaErradaLancaExcecaoENaoLoga() throws Exception {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(criarCliente());
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);

        try {
            autenticacao.entrar("ana@email.com", "000");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            assertEquals("E-mail ou senha incorretos.", e.getMessage());
        }
        assertNull(autenticacao.getUsuarioLogado());
    }

    @Test
    void emailInexistenteLancaExcecao() throws Exception {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(criarCliente());
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);

        try {
            autenticacao.entrar("outra@email.com", "123");
            fail("Deveria ter lançado ValidacaoException");
        } catch (ValidacaoException e) {
            assertEquals("E-mail ou senha incorretos.", e.getMessage());
        }
    }

    @Test
    void sairLimpaOUsuarioLogado() throws Exception {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(criarCliente());
        AutenticacaoService autenticacao = new AutenticacaoService(usuarios);
        autenticacao.entrar("ana@email.com", "123");

        autenticacao.sair();

        assertNull(autenticacao.getUsuarioLogado());
    }
}
