/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.service;

import com.rufood.exception.DadosInvalidosException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.UsuarioNaoEncontradoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.util.ValidadorUtil;

import java.util.Objects;

/**
 * Serviço de negócio responsável pelo gerenciamento de contas de usuários:
 * edição cadastral (CON-03) e remoção segura de contas (CON-04).
 */
public class ContaService {

    private final Repositorio<Usuario> repositorioUsuarios;
    private final GerenciadorSessao gerenciadorSessao;
    private final VerificadorIntegridadeConta verificadorIntegridade;

    public ContaService(Repositorio<Usuario> repositorioUsuarios) {
        this(repositorioUsuarios, new GerenciadorSessao(), VerificadorIntegridadeConta.semRestricoes());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios,
                        GerenciadorSessao gerenciadorSessao) {
        this(repositorioUsuarios, gerenciadorSessao, VerificadorIntegridadeConta.semRestricoes());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios,
                        GerenciadorSessao gerenciadorSessao,
                        VerificadorIntegridadeConta verificadorIntegridade) {
        if (repositorioUsuarios == null) {
            throw new IllegalArgumentException("O repositório de usuários não pode ser nulo.");
        }
        if (gerenciadorSessao == null) {
            throw new IllegalArgumentException("O gerenciador de sessão não pode ser nulo.");
        }
        if (verificadorIntegridade == null) {
            throw new IllegalArgumentException("O verificador de integridade não pode ser nulo.");
        }
        this.repositorioUsuarios = repositorioUsuarios;
        this.gerenciadorSessao = gerenciadorSessao;
        this.verificadorIntegridade = verificadorIntegridade;
    }

    public Usuario buscarUsuarioObrigatorio(String idUsuario) throws UsuarioNaoEncontradoException {
        if (idUsuario == null || idUsuario.trim().isEmpty()) {
            throw new IllegalArgumentException("O identificador do usuário não pode ser nulo ou vazio.");
        }
        return repositorioUsuarios.buscarPorId(idUsuario.trim())
                .orElseThrow(() -> new UsuarioNaoEncontradoException(
                        "Usuário não encontrado para o identificador: " + idUsuario));
    }

    public Usuario editarDadosComuns(String idUsuario, String novoNome, String novoLogin,
                                     String novoTelefone, Endereco novoEndereco)
            throws UsuarioNaoEncontradoException, DadosInvalidosException {
        Usuario usuario = buscarUsuarioObrigatorio(idUsuario);
        String loginNormalizado = ValidadorUtil.validarTextoObrigatorio(novoLogin, "Login");
        garantirLoginDisponivel(loginNormalizado, usuario.getId());

        usuario.atualizarDadosComuns(novoNome, loginNormalizado, novoTelefone, novoEndereco);
        salvarEPersistir(usuario);
        sincronizarSessaoSeMesmoUsuario(usuario);
        return usuario;
    }

    public Cliente editarCliente(String idCliente, String novoNome, String novoLogin,
                                 String novoTelefone, Endereco novoEndereco, String novoCpf)
            throws UsuarioNaoEncontradoException, DadosInvalidosException {
        Usuario usuario = buscarUsuarioObrigatorio(idCliente);
        if (!(usuario instanceof Cliente cliente)) {
            throw new DadosInvalidosException(
                    "A conta informada não pertence ao perfil Cliente (perfil atual: "
                            + usuario.getPerfil() + ").");
        }

        String loginNormalizado = ValidadorUtil.validarTextoObrigatorio(novoLogin, "Login");
        garantirLoginDisponivel(loginNormalizado, cliente.getId());

        cliente.atualizarCadastroCompleto(
                novoNome, loginNormalizado, novoTelefone, novoEndereco, novoCpf);
        salvarEPersistir(cliente);
        sincronizarSessaoSeMesmoUsuario(cliente);
        return cliente;
    }

    public Restaurante editarRestaurante(String idRestaurante, String novoNome, String novoLogin,
                                         String novoTelefone, Endereco novoEndereco,
                                         String novoCnpj, int novoLimitePedidosSimultaneos)
            throws UsuarioNaoEncontradoException, DadosInvalidosException {
        Usuario usuario = buscarUsuarioObrigatorio(idRestaurante);
        if (!(usuario instanceof Restaurante restaurante)) {
            throw new DadosInvalidosException(
                    "A conta informada não pertence ao perfil Restaurante (perfil atual: "
                            + usuario.getPerfil() + ").");
        }

        String loginNormalizado = ValidadorUtil.validarTextoObrigatorio(novoLogin, "Login");
        garantirLoginDisponivel(loginNormalizado, restaurante.getId());

        restaurante.atualizarCadastroCompleto(
                novoNome, loginNormalizado, novoTelefone, novoEndereco,
                novoCnpj, novoLimitePedidosSimultaneos);
        salvarEPersistir(restaurante);
        sincronizarSessaoSeMesmoUsuario(restaurante);
        return restaurante;
    }

    public Motoboy editarMotoboy(String idMotoboy, String novoNome, String novoLogin,
                                 String novoTelefone, Endereco novoEndereco,
                                 String novoCpf, String novaPlacaVeiculo)
            throws UsuarioNaoEncontradoException, DadosInvalidosException {
        Usuario usuario = buscarUsuarioObrigatorio(idMotoboy);
        if (!(usuario instanceof Motoboy motoboy)) {
            throw new DadosInvalidosException(
                    "A conta informada não pertence ao perfil Motoboy (perfil atual: "
                            + usuario.getPerfil() + ").");
        }

        String loginNormalizado = ValidadorUtil.validarTextoObrigatorio(novoLogin, "Login");
        garantirLoginDisponivel(loginNormalizado, motoboy.getId());

        motoboy.atualizarCadastroCompleto(
                novoNome, loginNormalizado, novoTelefone, novoEndereco,
                novoCpf, novaPlacaVeiculo);
        salvarEPersistir(motoboy);
        sincronizarSessaoSeMesmoUsuario(motoboy);
        return motoboy;
    }

    public void alterarSenha(String idUsuario, String senhaAtual, String novaSenha)
            throws UsuarioNaoEncontradoException, DadosInvalidosException {
        Usuario usuario = buscarUsuarioObrigatorio(idUsuario);
        usuario.alterarSenha(senhaAtual, novaSenha);
        salvarEPersistir(usuario);
    }

    public void removerConta(String idUsuario)
            throws UsuarioNaoEncontradoException, RemocaoContaException {
        Usuario usuario = buscarUsuarioObrigatorio(idUsuario);
        verificadorIntegridade.validarPermissaoRemocao(usuario);

        boolean removido = repositorioUsuarios.remover(usuario);
        if (!removido) {
            throw new UsuarioNaoEncontradoException(
                    "Não foi possível remover: usuário não encontrado no repositório (" + idUsuario + ").");
        }

        repositorioUsuarios.persistir();

        gerenciadorSessao.getUsuarioLogado()
                .filter(logado -> logado.equals(usuario))
                .ifPresent(logado -> gerenciadorSessao.encerrarSessao());
    }

    public void removerContaLogada()
            throws UsuarioNaoEncontradoException, RemocaoContaException {
        Usuario logado = gerenciadorSessao.getUsuarioLogado()
                .orElseThrow(() -> new RemocaoContaException(
                        "Não há nenhum usuário autenticado na sessão atual para remover a conta."));
        removerConta(logado.getId());
    }

    public GerenciadorSessao getGerenciadorSessao() {
        return gerenciadorSessao;
    }

    public Repositorio<Usuario> getRepositorioUsuarios() {
        return repositorioUsuarios;
    }

    private void garantirLoginDisponivel(String loginDesejado, String idUsuarioAtual)
            throws DadosInvalidosException {
        for (Usuario existente : repositorioUsuarios.listarTodos()) {
            if (!Objects.equals(existente.getId(), idUsuarioAtual)
                    && existente.getLogin().equalsIgnoreCase(loginDesejado)) {
                throw new DadosInvalidosException(
                        "O login '" + loginDesejado + "' já está em uso por outra conta.");
            }
        }
    }

    private void salvarEPersistir(Usuario usuario) {
        repositorioUsuarios.salvar(usuario);
        repositorioUsuarios.persistir();
    }

    private void sincronizarSessaoSeMesmoUsuario(Usuario usuarioAtualizado) {
        gerenciadorSessao.getUsuarioLogado()
                .filter(logado -> logado.equals(usuarioAtualizado))
                .ifPresent(logado -> gerenciadorSessao.iniciarSessao(usuarioAtualizado));
    }
}
