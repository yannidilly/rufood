package com.rufood.service;

import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Pedido;
import com.rufood.repository.Repositorio;

// Repositório falso dos testes: guarda os pedidos em memória e registra cada gravação
class RepositorioPedidosEmMemoria implements Repositorio<Pedido> {
    final List<Pedido> pedidos = new ArrayList<>();
    int gravacoes;

    @Override
    public void salvar(Pedido pedido) throws PersistenciaException {
        gravacoes++;
        if (!pedidos.contains(pedido)) {
            pedidos.add(pedido);
        }
    }

    @Override
    public Pedido buscar(int id) throws PersistenciaException {
        return pedidos.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    @Override
    public List<Pedido> listar() throws PersistenciaException {
        return List.copyOf(pedidos);
    }

    @Override
    public void remover(int id) throws PersistenciaException {
        pedidos.removeIf(p -> p.getId() == id);
    }
}
