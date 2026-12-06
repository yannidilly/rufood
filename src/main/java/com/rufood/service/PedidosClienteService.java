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
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Pedido;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;

// CLI-06: acompanha os pedidos do cliente sem notificação em tempo real, priorizando os que aguardam ação.
public class PedidosClienteService {

    private static final Comparator<Pedido> ORDEM_POR_ACAO =
            Comparator.comparingInt(PedidosClienteService::prioridade)
                    .thenComparingInt(Pedido::getId);

    public List<Pedido> listar(Usuario usuario, Collection<Pedido> pedidos) throws ValidacaoException {
        if (!(usuario instanceof Cliente)) {
            throw new ValidacaoException("Apenas usuários com perfil Cliente podem acompanhar seus pedidos.");
        }
        Cliente cliente = (Cliente) usuario;
        if (pedidos == null) {
            return List.of();
        }
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (pedido != null && pedido.getCliente() != null
                    && pedido.getCliente().getId() == cliente.getId()) {
                resultado.add(pedido);
            }
        }
        resultado.sort(ORDEM_POR_ACAO);
        return resultado;
    }

    // Consulta explícita ao repositório, sem polling nem notificação em tempo real.
    public List<Pedido> listar(Usuario usuario, Repositorio<Pedido> repositorio)
            throws ValidacaoException, PersistenciaException {
        if (repositorio == null) {
            throw new ValidacaoException("Informe um repositório de pedidos válido.");
        }
        return listar(usuario, repositorio.listar());
    }

    public boolean aguardaAcaoCliente(Pedido pedido) {
        return pedido != null && Cliente.class.equals(pedido.getStatus().getTipoResponsavel());
    }

    private static int prioridade(Pedido pedido) {
        StatusPedido status = pedido.getStatus();
        if (status == StatusPedido.EM_ENTREGA) {
            return 0;
        }
        if (status == StatusPedido.PREENCHENDO_PEDIDO) {
            return 1;
        }
        if (status == StatusPedido.ENTREGUE || status == StatusPedido.CANCELADO) {
            return 3;
        }
        return 2;
    }
}
