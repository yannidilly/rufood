package com.rufood.service;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.repository.UsuarioRepositorio;

public class ClienteService {

    private final UsuarioRepositorio usuarioRepositorio;

    public ClienteService() {
        this(null);
    }

    public ClienteService(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }
    
    private void validarCliente(Cliente cliente) throws ValidacaoException {
        if(cliente == null)
            throw new ValidacaoException("Cliente inválido");
    }

    public double consultarSaldo(Cliente cliente) throws ValidacaoException {
        validarCliente(cliente);
        return cliente.getSaldo();
    }

    public void adicionarCredito(Cliente cliente, double valor) throws ValidacaoException {
        validarCliente(cliente);
        cliente.adicionarCredito(valor);
    }

    public void adicionarCreditoEPersistir(Cliente cliente, double valor)
            throws ValidacaoException, PersistenciaException {
        adicionarCredito(cliente, valor);
        if (usuarioRepositorio != null) {
            usuarioRepositorio.salvar(cliente);
        }
    }
}
