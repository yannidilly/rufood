package com.rufood.service;

import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cliente;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;

// Repositório falso dos testes: guarda o saldo que o cliente tinha em cada gravação
class RepositorioUsuariosEmMemoria implements Repositorio<Usuario> {
    final List<Usuario> salvos = new ArrayList<>();
    final List<Double> saldosGravados = new ArrayList<>();

    @Override
    public void salvar(Usuario usuario) throws PersistenciaException {
        salvos.add(usuario);
        if (usuario instanceof Cliente cliente) {
            saldosGravados.add(cliente.getSaldo());
        }
    }

    @Override
    public Usuario buscar(int id) throws PersistenciaException {
        return salvos.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
    }

    @Override
    public List<Usuario> listar() throws PersistenciaException {
        return List.copyOf(salvos);
    }

    @Override
    public void remover(int id) throws PersistenciaException {
        salvos.removeIf(u -> u.getId() == id);
    }
}
