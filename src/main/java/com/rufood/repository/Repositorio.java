package com.rufood.repository;

import java.util.List;

import com.rufood.exception.PersistenciaException;

public interface Repositorio<T> {

    // Exemplo pronto: recebe um objeto do tipo T e não devolve nada
    void salvar(T objeto) throws PersistenciaException;

    // buscar: recebe o id e devolve o objeto encontrado (do tipo T)
    T buscar(int id) throws PersistenciaException;

    // listar: não recebe nada e devolve uma lista de objetos do tipo T
    List<T> listar() throws PersistenciaException;

    // remover: recebe o id e não devolve nada
    void remover(int id) throws PersistenciaException;
}