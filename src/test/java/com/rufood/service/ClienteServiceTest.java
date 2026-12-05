package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.repository.UsuarioRepositorio;

class ClienteServiceTest {

    @TempDir
    Path pastaTemp;

    /** Repositório simples em memória para testar o contrato de {@link ClienteService}. */
    private static class UsuarioRepositorioEmMemoria implements Repositorio<Usuario> {
        private final List<Usuario> dados = new ArrayList<>();
        private boolean falharAoSalvar;
        private int salvamentos;

        @Override
        public void salvar(Usuario objeto) throws PersistenciaException {
            if (falharAoSalvar) {
                throw new PersistenciaException("Erro simulado ao salvar usuário");
            }
            salvamentos++;
            for (int i = 0; i < dados.size(); i++) {
                if (dados.get(i).getId() == objeto.getId()) {
                    dados.set(i, objeto);
                    return;
                }
            }
            dados.add(objeto);
        }

        @Override
        public Usuario buscar(int id) {
            for (Usuario u : dados) {
                if (u.getId() == id) {
                    return u;
                }
            }
            return null;
        }

        @Override
        public List<Usuario> listar() {
            return new ArrayList<>(dados);
        }

        @Override
        public void remover(int id) {
            dados.removeIf(u -> u.getId() == id);
        }
    }

    private Cliente novoCliente(double saldoInicial) throws ValidacaoException {
        return new Cliente("Ana", "ana@rufood.com", "123", new Endereco(2, 3), "52998224725", saldoInicial);
    }

    @Test
    void deveConsultarSaldoDeClienteValido() throws ValidacaoException {
        ClienteService service = new ClienteService(new UsuarioRepositorioEmMemoria());
        Cliente cliente = novoCliente(50.0);

        assertEquals(50.0, service.consultarSaldo(cliente), 0.0001);
    }

    @Test
    void deveLancarExcecaoAoConsultarSaldoDeClienteNulo() {
        ClienteService service = new ClienteService(new UsuarioRepositorioEmMemoria());

        assertThrows(ValidacaoException.class, () -> service.consultarSaldo(null));
    }

    @Test
    void deveAdicionarCreditoEPersistirClienteAtualizadoNoRepositorio()
            throws ValidacaoException, PersistenciaException {
        UsuarioRepositorioEmMemoria repositorio = new UsuarioRepositorioEmMemoria();
        Cliente cliente = novoCliente(50.0);
        repositorio.salvar(cliente);

        ClienteService service = new ClienteService(repositorio);
        service.adicionarCredito(cliente, 25.0);

        assertEquals(75.0, service.consultarSaldo(cliente), 0.0001);
        assertEquals(1, repositorio.listar().size());

        Cliente salvo = assertInstanceOf(Cliente.class, repositorio.buscar(cliente.getId()));
        assertEquals(75.0, salvo.getSaldo(), 0.0001);
    }

    @Test
    void devePersistirSaldoEmArquivoComUsuarioRepositorio()
            throws ValidacaoException, PersistenciaException {
        Path arquivo = pastaTemp.resolve("usuarios.csv");
        UsuarioRepositorio repoInicial = new UsuarioRepositorio(arquivo);
        Cliente cliente = novoCliente(50.0);
        repoInicial.salvar(cliente);

        ClienteService service = new ClienteService(repoInicial);
        service.adicionarCredito(cliente, 25.0);

        UsuarioRepositorio repoRecarregado = new UsuarioRepositorio(arquivo);
        assertEquals(1, repoRecarregado.listar().size());
        Cliente salvo = assertInstanceOf(Cliente.class, repoRecarregado.buscar(cliente.getId()));
        assertEquals(75.0, salvo.getSaldo(), 0.0001);
    }

    @Test
    void deveAdicionarCreditoSemFalharQuandoRepositorioForNulo()
            throws ValidacaoException, PersistenciaException {
        ClienteService service = new ClienteService(null);
        Cliente cliente = novoCliente(30.0);

        service.adicionarCredito(cliente, 15.0);

        assertEquals(45.0, service.consultarSaldo(cliente), 0.0001);
    }

    @Test
    void deveLancarValidacaoENaoSalvarQuandoClienteNuloOuValorInvalido() throws ValidacaoException {
        UsuarioRepositorioEmMemoria repositorio = new UsuarioRepositorioEmMemoria();
        ClienteService service = new ClienteService(repositorio);
        Cliente cliente = novoCliente(20.0);

        assertThrows(ValidacaoException.class, () -> service.adicionarCredito(null, 10.0));
        assertThrows(ValidacaoException.class, () -> service.adicionarCredito(cliente, 0.0));
        assertThrows(ValidacaoException.class, () -> service.adicionarCredito(cliente, -5.0));

        assertEquals(20.0, cliente.getSaldo(), 0.0001);
        assertFalse(repositorio.salvamentos > 0);
    }

    @Test
    void devePropagarPersistenciaExceptionQuandoRepositorioFalharAoSalvar() throws ValidacaoException {
        UsuarioRepositorioEmMemoria repositorio = new UsuarioRepositorioEmMemoria();
        repositorio.falharAoSalvar = true;
        ClienteService service = new ClienteService(repositorio);
        Cliente cliente = novoCliente(40.0);

        assertThrows(PersistenciaException.class, () -> service.adicionarCredito(cliente, 10.0));
    }
}
