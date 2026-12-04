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

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;

public class ClienteService {
    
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
        // TODO (PER-02/PER-03): Salvar cliente atualizado no repositório
    }
}
