package com.rufood.service;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;

public class ClienteService {

    private final Repositorio<Usuario> repositorio;

    public ClienteService() {
        this(null);
    }

    public ClienteService(Repositorio<Usuario> repositorio) {
        this.repositorio = repositorio;
    }

    private void validarCliente(Cliente cliente) throws ValidacaoException {
        if (cliente == null) {
            throw new ValidacaoException("Cliente inválido");
        }
    }

    public double consultarSaldo(Cliente cliente) throws ValidacaoException {
        validarCliente(cliente);
        return cliente.getSaldo();
    }

    public void adicionarCredito(Cliente cliente, double valor) throws ValidacaoException, PersistenciaException {
        validarCliente(cliente);
        cliente.adicionarCredito(valor);
        if (repositorio != null) {
            repositorio.salvar(cliente);
        }
    }

    public void adicionarCreditoEPersistir(Cliente cliente, double valor)
            throws ValidacaoException, PersistenciaException {
        adicionarCredito(cliente, valor);
    }
}
