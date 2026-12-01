package com.rufood.service;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;

public class ClienteService {
    
    public double consultarSaldo(Cliente cliente) throws ValidacaoException {
        if(cliente == null)
            throw new ValidacaoException("Cliente inválido");
        return cliente.getSaldo();
    }

    public void adicionarCredito(Cliente cliente, double valor) throws ValidacaoException {
        if(cliente == null)
            throw new ValidacaoException("Cliente inválido");
        cliente.adicionarCredito(valor);
    }
    // TODO (PER-02/PER-03): Salvar cliente atualizado no repositório
}
