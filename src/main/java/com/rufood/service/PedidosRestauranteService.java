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
    // Quando informados, cada mudança de situação do pedido e o estorno ao cliente são gravados (PER-03)
    private final Repositorio<Pedido> repositorio;
    private final Repositorio<Usuario> usuarios;

    public PedidosRestauranteService() {
        this(null);
    }

    public PedidosRestauranteService(Repositorio<Pedido> repositorio) {
        this(repositorio, null);
    }

    public PedidosRestauranteService(Repositorio<Pedido> repositorio, Repositorio<Usuario> usuarios) {
        this.repositorio = repositorio;
        this.usuarios = usuarios;
    }

    // Lê os pedidos do repositório (quando houver) em vez da lista em memória do restaurante
    public List<Pedido> listar(Restaurante restaurante) throws PersistenciaException {
        List<Pedido> pedidos = (repositorio != null) ? repositorio.listar() : restaurante.getPedidos();
        return listar(restaurante, pedidos);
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
        salvar(pedido);
    }

    // REST-05: recusar cancela o pedido (CANCELADO) e devolve o valor cobrado ao saldo do cliente
    public void recusar(Restaurante restaurante, Pedido pedido) throws ValidacaoException, PersistenciaException {
        exigirInformados(restaurante, pedido);
        pedido.recusarPedido(restaurante);
        salvar(pedido);
        if (usuarios != null && pedido.getCliente() != null) {
            usuarios.salvar(pedido.getCliente());
        }
    }

    // REST-05: o pedido em preparo fica pronto e passa a aguardar a retirada (AGUARDANDO_RETIRADA) pelos motoboys
    public void marcarPronto(Restaurante restaurante, Pedido pedido)
            throws ValidacaoException, LimitePedidosException, PersistenciaException {
        exigirInformados(restaurante, pedido);
        if (!restaurante.equals(pedido.getRestaurante())) {
            throw new ValidacaoException("Esse pedido pertence a outro restaurante.");
        }
        if (pedido.getStatus() != StatusPedido.EM_PREPARO) {
            throw new ValidacaoException("Só é possível marcar como pronto um pedido em preparo.");
        }
        pedido.avancarPedido(restaurante);
        salvar(pedido);
    }

    private void salvar(Pedido pedido) throws PersistenciaException {
        if (repositorio != null) {
            repositorio.salvar(pedido);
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
