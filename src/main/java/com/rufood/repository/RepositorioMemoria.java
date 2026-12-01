/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.repository;

import com.rufood.model.Identificavel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Implementação genérica em memória de {@link Repositorio} para testes e integração.
 * Respeita encapsulamento de coleções (retorna visão imutável de cópia defensiva)
 * e remoção segura com {@link Iterator} e {@code equals}/{@code hashCode}.
 *
 * @param <T> tipo da entidade identificável
 */
// TODO: Substituir pela implementação real do [Membro responsável / PER-01 e PER-02] com persistência definitiva
public class RepositorioMemoria<T extends Identificavel> implements Repositorio<T> {

    private final List<T> elementos = new ArrayList<>();
    private final Runnable acaoPersistencia;
    private int contadorPersistencia;

    public RepositorioMemoria() {
        this(() -> { });
    }

    public RepositorioMemoria(Runnable acaoPersistencia) {
        if (acaoPersistencia == null) {
            throw new IllegalArgumentException("A ação de persistência não pode ser nula.");
        }
        this.acaoPersistencia = acaoPersistencia;
    }

    @Override
    public void salvar(T entidade) {
        if (entidade == null || entidade.getId() == null || entidade.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("A entidade e seu identificador não podem ser nulos ou vazios.");
        }
        for (int i = 0; i < elementos.size(); i++) {
            if (elementos.get(i).equals(entidade)
                    || elementos.get(i).getId().equals(entidade.getId())) {
                elementos.set(i, entidade);
                return;
            }
        }
        elementos.add(entidade);
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String idLimpo = id.trim();
        for (T elemento : elementos) {
            if (elemento.getId().equals(idLimpo)) {
                return Optional.of(elemento);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<T> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(elementos));
    }

    @Override
    public boolean remover(T entidade) {
        if (entidade == null) {
            throw new IllegalArgumentException("A entidade a ser removida não pode ser nula.");
        }
        Iterator<T> iterator = elementos.iterator();
        while (iterator.hasNext()) {
            T atual = iterator.next();
            if (atual.equals(entidade)) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removerPorId(String id) {
        if (id == null) {
            return false;
        }
        String idLimpo = id.trim();
        Iterator<T> iterator = elementos.iterator();
        while (iterator.hasNext()) {
            T atual = iterator.next();
            if (atual.getId().equals(idLimpo)) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public void persistir() {
        contadorPersistencia++;
        acaoPersistencia.run();
    }

    public int getContadorPersistencia() {
        return contadorPersistencia;
    }
}
