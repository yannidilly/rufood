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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;

public class PedidosRestauranteService {
    public List<Pedido> listar(Restaurante restaurante, List<Pedido> pedidos) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            Restaurante responsavel = pedido.getRestaurante();
            if (responsavel != null && responsavel.getId() == restaurante.getId()
                    && pedido.getStatus() != StatusPedido.PREENCHENDO_PEDIDO) {
                resultado.add(pedido);
            }
        }
        resultado.sort(Comparator.comparingInt(this::prioridade));
        return resultado;
    }

    // REST-05: aceitar coloca o pedido em preparo (EM_PREPARO), respeitando o limite do restaurante
    public void aceitar(Restaurante restaurante, Pedido pedido) throws ValidacaoException, LimitePedidosException {
        exigirInformados(restaurante, pedido);
        pedido.aceitarPedido(restaurante);
    }

    // REST-05: recusar cancela o pedido (CANCELADO) e devolve o valor cobrado ao saldo do cliente
    public void recusar(Restaurante restaurante, Pedido pedido) throws ValidacaoException {
        exigirInformados(restaurante, pedido);
        pedido.recusarPedido(restaurante);
    }

    private void exigirInformados(Restaurante restaurante, Pedido pedido) throws ValidacaoException {
        if (restaurante == null || pedido == null) {
            throw new ValidacaoException("Informe o restaurante e o pedido.");
        }
    }

    private int prioridade(Pedido pedido) {
        StatusPedido status = pedido.getStatus();
        if (status == StatusPedido.AGUARDANDO_ACEITE || status == StatusPedido.EM_PREPARO) {
            return 0;
        }
        return 1;
    }
}
