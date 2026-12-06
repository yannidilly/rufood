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
import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;

public class PedidosRestauranteService {

    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Usuario> usuarioRepositorio;

    public PedidosRestauranteService() {
        this(null, null);
    }

    public PedidosRestauranteService(
            Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Usuario> usuarioRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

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
    public void aceitar(Restaurante restaurante, Pedido pedido)
            throws ValidacaoException, LimitePedidosException, PersistenciaException {
        exigirInformados(restaurante, pedido);
        pedido.aceitarPedido(restaurante);
        if (pedidoRepositorio != null) {
            pedidoRepositorio.salvar(pedido);
        }
    }

    // REST-05 / DOM-06: concluir preparo coloca o pedido em AGUARDANDO_RETIRADA para o motoboy (MOT-02)
    public void marcarProntoParaRetirada(Restaurante restaurante, Pedido pedido)
            throws ValidacaoException, LimitePedidosException, PersistenciaException {
        exigirInformados(restaurante, pedido);
        if (pedido.getStatus() != StatusPedido.EM_PREPARO) {
            throw new ValidacaoException("Só é possível marcar como pronto um pedido em preparo.");
        }
        pedido.avancarPedido(restaurante);
        if (pedidoRepositorio != null) {
            pedidoRepositorio.salvar(pedido);
        }
    }

    // REST-05: recusar cancela o pedido (CANCELADO) e devolve o valor cobrado ao saldo do cliente
    public void recusar(Restaurante restaurante, Pedido pedido)
            throws ValidacaoException, PersistenciaException {
        exigirInformados(restaurante, pedido);
        pedido.recusarPedido(restaurante);
        if (pedidoRepositorio != null) {
            pedidoRepositorio.salvar(pedido);
        }
        if (usuarioRepositorio != null && pedido.getCliente() != null) {
            usuarioRepositorio.salvar(pedido.getCliente());
        }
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
