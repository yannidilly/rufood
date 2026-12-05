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

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.util.Validador;

/**
 * Serviço de negócio responsável pelo gerenciamento de contas de usuário:
 * edição cadastral (CON-03) e remoção segura de conta (CON-04) para Cliente, Restaurante e Motoboy,
 * integrado à persistência em arquivo ({@link UsuarioRepositorio}), autenticação ({@link AutenticacaoService})
 * e verificação de pedidos em andamento ({@link Pedido} / {@link com.rufood.model.StatusPedido}).
 */
public class ContaService {

    private final Repositorio<Usuario> repositorioUsuarios;
    private final AutenticacaoService autenticacaoService;
    private final VerificadorIntegridadeConta verificadorIntegridade;

    public ContaService() {
        this(new UsuarioRepositorio(), new AutenticacaoService(Collections.emptyList()),
                VerificadorIntegridadeConta.semPedidosAtivos());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios) {
        this(repositorioUsuarios, new AutenticacaoService(Collections.emptyList()),
                VerificadorIntegridadeConta.semPedidosAtivos());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios, AutenticacaoService autenticacaoService) {
        this(repositorioUsuarios, autenticacaoService, VerificadorIntegridadeConta.semPedidosAtivos());
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios,
                        AutenticacaoService autenticacaoService,
                        Supplier<? extends Collection<Pedido>> fornecedorPedidos) {
        this(repositorioUsuarios, autenticacaoService, VerificadorIntegridadeConta.porPedidos(fornecedorPedidos));
    }

    public ContaService(Repositorio<Usuario> repositorioUsuarios,
                        AutenticacaoService autenticacaoService,
                        VerificadorIntegridadeConta verificadorIntegridade) {
        this.repositorioUsuarios = repositorioUsuarios;
        this.autenticacaoService = (autenticacaoService != null)
                ? autenticacaoService
                : new AutenticacaoService(Collections.emptyList());
        this.verificadorIntegridade = (verificadorIntegridade != null)
                ? verificadorIntegridade
                : VerificadorIntegridadeConta.semPedidosAtivos();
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
        persistirSeConfigurado(usuario);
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

        persistirSeConfigurado(cliente);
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

        persistirSeConfigurado(restaurante);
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

        persistirSeConfigurado(motoboy);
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
        persistirSeConfigurado(usuario);
    }

    /**
     * Remove a conta correspondente ao ID informado após validar existência e integridade
     * (bloqueando a remoção caso haja pedidos em andamento). Atualiza a persistência real
     * ({@link UsuarioRepositorio}) e encerra a sessão caso o usuário removido esteja autenticado.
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
     * Remove a conta do usuário atualmente autenticado em {@link AutenticacaoService} e encerra a sessão.
     */
    public void removerContaLogada()
            throws ValidacaoException, PersistenciaException, RemocaoContaException {
        Usuario logado = autenticacaoService.getUsuarioLogado();
        if (logado == null) {
            throw new RemocaoContaException(
                    "Não há nenhum usuário autenticado na sessão atual para remover a conta.");
        }
        removerConta(logado.getId());
    }

    public Repositorio<Usuario> getRepositorioUsuarios() {
        return repositorioUsuarios;
    }

    public AutenticacaoService getAutenticacaoService() {
        return autenticacaoService;
    }

    public VerificadorIntegridadeConta getVerificadorIntegridade() {
        return verificadorIntegridade;
    }

    private void removerContaValidada(Usuario usuario)
            throws PersistenciaException, RemocaoContaException {
        verificadorIntegridade.validarPermissaoRemocao(usuario);
        Repositorio<Usuario> repo = exigirRepositorio();
        repo.remover(usuario.getId());

        Usuario logado = autenticacaoService.getUsuarioLogado();
        if (logado != null && logado.getId() == usuario.getId()) {
            autenticacaoService.sair();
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

    private void persistirSeConfigurado(Usuario usuario) throws PersistenciaException {
        if (repositorioUsuarios != null) {
            repositorioUsuarios.salvar(usuario);
        }
    }
}
