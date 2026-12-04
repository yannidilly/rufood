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

import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.util.Validador;

/**
 * Serviço de negócio responsável pelo gerenciamento de contas de usuário:
 * edição cadastral (CON-03) e remoção segura de conta (CON-04) para Cliente, Restaurante e Motoboy.
 */
public class ContaService {

    // TODO [PLACEHOLDER - Aguardando PER-02]: injetar a implementação definitiva de Repositorio<Usuario> (persistência em arquivo)
    private final Repositorio<Usuario> repositorioUsuarios;
    // TODO [PLACEHOLDER - Aguardando CON-02]: integrar com o gerenciador de sessão oficial do módulo de autenticação
    private final GerenciadorSessao gerenciadorSessao;
    // TODO [PLACEHOLDER - Aguardando DOM-05/DOM-06]: injetar verificador conectado ao repositório/serviço real de Pedidos
    private final VerificadorIntegridadeConta verificadorIntegridade;

    public ContaService() {
        this(null, new GerenciadorSessao(), VerificadorIntegridadeConta.semRestricoes());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios) {
        this(repositorioUsuarios, new GerenciadorSessao(), VerificadorIntegridadeConta.semRestricoes());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios, GerenciadorSessao gerenciadorSessao) {
        this(repositorioUsuarios, gerenciadorSessao, VerificadorIntegridadeConta.semRestricoes());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios,
                        GerenciadorSessao gerenciadorSessao,
                        VerificadorIntegridadeConta verificadorIntegridade) {
        this.repositorioUsuarios = repositorioUsuarios;
        this.gerenciadorSessao = (gerenciadorSessao != null) ? gerenciadorSessao : new GerenciadorSessao();
        this.verificadorIntegridade = (verificadorIntegridade != null)
                ? verificadorIntegridade
                : VerificadorIntegridadeConta.semRestricoes();
    }

    public Usuario buscarUsuarioObrigatorio(int idUsuario) throws ValidacaoException, PersistenciaException {
        Validador.validarPositivo(idUsuario, "ID do usuário");
        Repositorio<Usuario> repo = exigirRepositorio();
        Usuario encontrado = repo.buscar(idUsuario);
        if (encontrado == null) {
            throw new ValidacaoException("Usuário não encontrado para o ID informado: " + idUsuario);
        }
        return encontrado;
    }

    public Usuario editarDadosComuns(int idUsuario, String novoNome, String novoEmail, Endereco novoEndereco)
            throws ValidacaoException, PersistenciaException {
        Usuario usuario = buscarUsuarioObrigatorio(idUsuario);
        return editarDadosComuns(usuario, novoNome, novoEmail, novoEndereco);
    }

    public Usuario editarDadosComuns(Usuario usuario, String novoNome, String novoEmail, Endereco novoEndereco)
            throws ValidacaoException, PersistenciaException {
        validarUsuarioNaoNulo(usuario);
        Validador.validarNome(novoNome);
        String emailValidado = validarEmailDisponivel(novoEmail, usuario.getId());
        validarEndereco(novoEndereco);

        aplicarDadosComuns(usuario, novoNome, emailValidado, novoEndereco);
        persistirESincronizar(usuario);
        return usuario;
    }

    public Cliente editarCliente(int idCliente, String novoNome, String novoEmail,
                                 Endereco novoEndereco, String novoCpf)
            throws ValidacaoException, PersistenciaException {
        Usuario usuario = buscarUsuarioObrigatorio(idCliente);
        if (!(usuario instanceof Cliente cliente)) {
            throw new ValidacaoException("A conta informada não pertence ao perfil Cliente.");
        }
        return editarCliente(cliente, novoNome, novoEmail, novoEndereco, novoCpf);
    }

    public Cliente editarCliente(Cliente cliente, String novoNome, String novoEmail,
                                 Endereco novoEndereco, String novoCpf)
            throws ValidacaoException, PersistenciaException {
        validarUsuarioNaoNulo(cliente);
        Validador.validarNome(novoNome);
        String emailValidado = validarEmailDisponivel(novoEmail, cliente.getId());
        validarEndereco(novoEndereco);
        Validador.validarCpf(novoCpf);

        aplicarDadosComuns(cliente, novoNome, emailValidado, novoEndereco);
        cliente.setCpf(novoCpf.trim());

        persistirESincronizar(cliente);
        return cliente;
    }

    public Restaurante editarRestaurante(int idRestaurante, String novoNome, String novoEmail,
                                         Endereco novoEndereco, String novoCnpj, String novoTipoComida,
                                         int novaHoraAbertura, int novaHoraFechamento,
                                         boolean aberto, int novoLimitePedidos)
            throws ValidacaoException, PersistenciaException {
        Usuario usuario = buscarUsuarioObrigatorio(idRestaurante);
        if (!(usuario instanceof Restaurante restaurante)) {
            throw new ValidacaoException("A conta informada não pertence ao perfil Restaurante.");
        }
        return editarRestaurante(
                restaurante, novoNome, novoEmail, novoEndereco, novoCnpj,
                novoTipoComida, novaHoraAbertura, novaHoraFechamento, aberto, novoLimitePedidos);
    }

    public Restaurante editarRestaurante(Restaurante restaurante, String novoNome, String novoEmail,
                                         Endereco novoEndereco, String novoCnpj, String novoTipoComida,
                                         int novaHoraAbertura, int novaHoraFechamento,
                                         boolean aberto, int novoLimitePedidos)
            throws ValidacaoException, PersistenciaException {
        validarUsuarioNaoNulo(restaurante);
        Validador.validarNome(novoNome);
        String emailValidado = validarEmailDisponivel(novoEmail, restaurante.getId());
        validarEndereco(novoEndereco);
        Validador.validarCnpj(novoCnpj);
        Validador.validarObrigatorio(novoTipoComida, "Tipo de comida");
        if (novaHoraAbertura < 0 || novaHoraAbertura > 23
                || novaHoraFechamento < 0 || novaHoraFechamento > 23) {
            throw new ValidacaoException("Informe horários entre 0 e 23 horas.");
        }
        Validador.validarPositivo(novoLimitePedidos, "Limite de pedidos");

        restaurante.configurarFuncionamento(novoTipoComida, novaHoraAbertura, novaHoraFechamento, aberto);
        aplicarDadosComuns(restaurante, novoNome, emailValidado, novoEndereco);
        restaurante.setCnpj(novoCnpj.trim());
        restaurante.setLimitePedidos(novoLimitePedidos);

        persistirESincronizar(restaurante);
        return restaurante;
    }

    public Motoboy editarMotoboy(int idMotoboy, String novoNome, String novoEmail,
                                 Endereco novoEndereco, String novoCpf,
                                 double novoFreteMinimo, int novoVolumeMaximo, boolean disponivel)
            throws ValidacaoException, PersistenciaException {
        Usuario usuario = buscarUsuarioObrigatorio(idMotoboy);
        if (!(usuario instanceof Motoboy motoboy)) {
            throw new ValidacaoException("A conta informada não pertence ao perfil Motoboy.");
        }
        return editarMotoboy(
                motoboy, novoNome, novoEmail, novoEndereco, novoCpf,
                novoFreteMinimo, novoVolumeMaximo, disponivel);
    }

    public Motoboy editarMotoboy(Motoboy motoboy, String novoNome, String novoEmail,
                                 Endereco novoEndereco, String novoCpf,
                                 double novoFreteMinimo, int novoVolumeMaximo, boolean disponivel)
            throws ValidacaoException, PersistenciaException {
        validarUsuarioNaoNulo(motoboy);
        Validador.validarNome(novoNome);
        String emailValidado = validarEmailDisponivel(novoEmail, motoboy.getId());
        validarEndereco(novoEndereco);
        Validador.validarCpf(novoCpf);
        if (!Double.isFinite(novoFreteMinimo)) {
            throw new ValidacaoException("O campo Frete mínimo deve ser um valor numérico válido.");
        }
        Validador.validarPositivo(novoFreteMinimo, "Frete mínimo");
        Validador.validarPositivo(novoVolumeMaximo, "Volume máximo");

        aplicarDadosComuns(motoboy, novoNome, emailValidado, novoEndereco);
        motoboy.setCpf(novoCpf.trim());
        motoboy.setFreteMinimo(novoFreteMinimo);
        motoboy.setVolumeMaximo(novoVolumeMaximo);
        motoboy.setDisponivel(disponivel);

        persistirESincronizar(motoboy);
        return motoboy;
    }

    public void alterarSenha(int idUsuario, String senhaAtual, String novaSenha)
            throws ValidacaoException, PersistenciaException {
        Usuario usuario = buscarUsuarioObrigatorio(idUsuario);
        alterarSenha(usuario, senhaAtual, novaSenha);
    }

    public void alterarSenha(Usuario usuario, String senhaAtual, String novaSenha)
            throws ValidacaoException, PersistenciaException {
        validarUsuarioNaoNulo(usuario);
        Validador.validarObrigatorio(senhaAtual, "Senha atual");
        if (usuario.getSenha() == null || !usuario.getSenha().equals(senhaAtual)) {
            throw new ValidacaoException("A senha atual informada está incorreta.");
        }
        Validador.validarObrigatorio(novaSenha, "Nova senha");

        usuario.setSenha(novaSenha.trim());
        persistirESincronizar(usuario);
    }

    /**
     * Remove a conta correspondente ao ID informado após validar existência e integridade
     * (bloqueando a remoção caso haja pedidos em andamento). Se a conta removida estiver
     * autenticada na sessão atual, a sessão é encerrada automaticamente.
     */
    public void removerConta(int idUsuario)
            throws ValidacaoException, PersistenciaException, RemocaoContaException {
        Usuario usuario = buscarUsuarioObrigatorio(idUsuario);
        removerContaValidada(usuario);
    }

    /**
     * Remove a conta informada após confirmar sua existência no repositório e validar regras
     * de integridade (como ausência de pedidos em andamento).
     */
    public void removerConta(Usuario usuario)
            throws ValidacaoException, PersistenciaException, RemocaoContaException {
        validarUsuarioNaoNulo(usuario);
        Usuario existente = buscarUsuarioObrigatorio(usuario.getId());
        removerContaValidada(existente);
    }

    /**
     * Remove a conta do usuário atualmente autenticado na sessão e encerra a sessão.
     */
    public void removerContaLogada()
            throws ValidacaoException, PersistenciaException, RemocaoContaException {
        Usuario logado = gerenciadorSessao.getUsuarioLogado()
                .orElseThrow(() -> new RemocaoContaException(
                        "Não há nenhum usuário autenticado na sessão atual para remover a conta."));
        removerConta(logado.getId());
    }

    public Repositorio<Usuario> getRepositorioUsuarios() {
        return repositorioUsuarios;
    }

    public GerenciadorSessao getGerenciadorSessao() {
        return gerenciadorSessao;
    }

    public VerificadorIntegridadeConta getVerificadorIntegridade() {
        return verificadorIntegridade;
    }

    private void removerContaValidada(Usuario usuario)
            throws PersistenciaException, RemocaoContaException {
        verificadorIntegridade.validarPermissaoRemocao(usuario);
        Repositorio<Usuario> repo = exigirRepositorio();
        repo.remover(usuario.getId());

        if (gerenciadorSessao.getUsuarioLogado().isPresent()
                && gerenciadorSessao.getUsuarioLogado().get().getId() == usuario.getId()) {
            gerenciadorSessao.encerrarSessao();
        }
    }

    private Repositorio<Usuario> exigirRepositorio() throws PersistenciaException {
        if (repositorioUsuarios == null) {
            throw new PersistenciaException("Repositório de usuários ainda não foi configurado.");
        }
        return repositorioUsuarios;
    }

    private void validarUsuarioNaoNulo(Usuario usuario) throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("O usuário informado é inválido.");
        }
    }

    private void validarEndereco(Endereco endereco) throws ValidacaoException {
        if (endereco == null) {
            throw new ValidacaoException("O endereço é obrigatório.");
        }
    }

    private String validarEmailDisponivel(String email, int idUsuarioAtual)
            throws ValidacaoException, PersistenciaException {
        Validador.validarObrigatorio(email, "E-mail");
        String emailLimpo = email.trim();
        int posArroba = emailLimpo.indexOf('@');
        int posPonto = emailLimpo.lastIndexOf('.');
        if (posArroba <= 0 || posPonto <= posArroba + 1 || posPonto >= emailLimpo.length() - 1) {
            throw new ValidacaoException("O e-mail informado é inválido.");
        }

        if (repositorioUsuarios != null) {
            List<Usuario> cadastrados = repositorioUsuarios.listar();
            if (cadastrados != null) {
                for (Usuario existente : cadastrados) {
                    if (existente != null
                            && existente.getId() != idUsuarioAtual
                            && existente.getEmail() != null
                            && existente.getEmail().equalsIgnoreCase(emailLimpo)) {
                        throw new ValidacaoException(
                                "O e-mail '" + emailLimpo + "' já está cadastrado em outra conta.");
                    }
                }
            }
        }
        return emailLimpo;
    }

    private void aplicarDadosComuns(Usuario usuario, String nome, String email, Endereco endereco) {
        usuario.setNome(nome.trim());
        usuario.setEmail(email);
        usuario.setEndereco(endereco);
    }

    private void persistirESincronizar(Usuario usuario) throws ValidacaoException, PersistenciaException {
        if (repositorioUsuarios != null) {
            repositorioUsuarios.salvar(usuario);
        }
        if (gerenciadorSessao.getUsuarioLogado().isPresent()
                && gerenciadorSessao.getUsuarioLogado().get().getId() == usuario.getId()) {
            gerenciadorSessao.iniciarSessao(usuario);
        }
    }
}
