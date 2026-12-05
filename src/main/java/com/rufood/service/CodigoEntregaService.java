package com.rufood.service;

import com.rufood.exception.AcessoNegadoException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Pedido;
import com.rufood.model.Usuario;

// CLI-07: exibe ao cliente o código de entrega do pedido, gerado na criação do pedido.
public class CodigoEntregaService {

    public String exibirCodigoEntrega(Usuario usuario, Pedido pedido)
            throws ValidacaoException, AcessoNegadoException {
        if (!(usuario instanceof Cliente)) {
            throw new AcessoNegadoException("O código de entrega é visível apenas ao cliente do pedido.");
        }
        if (pedido == null) {
            throw new ValidacaoException("Informe o pedido.");
        }
        return pedido.getCodigoEntrega(usuario);
    }
}
