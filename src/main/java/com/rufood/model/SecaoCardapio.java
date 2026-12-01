/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.exception.DadosInvalidosException;
import com.rufood.util.ValidadorUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Representa uma seção temática do cardápio (ex.: Pratos Executivos, Bebidas, Sobremesas).
 */
// TODO: Substituir pela implementação real do [Membro responsável / DOM-04] na integração
public class SecaoCardapio {

    private final String nome;
    private final List<ItemCardapio> itens = new ArrayList<>();

    public SecaoCardapio(String nome) throws DadosInvalidosException {
        this.nome = ValidadorUtil.validarNome(nome);
    }

    public void adicionarItem(ItemCardapio item) {
        if (item == null) {
            throw new IllegalArgumentException("O item de cardápio não pode ser nulo.");
        }
        if (!itens.contains(item)) {
            itens.add(item);
        }
    }

    public boolean removerItem(String idItem) {
        if (idItem == null) {
            return false;
        }
        String alvo = idItem.trim();
        Iterator<ItemCardapio> it = itens.iterator();
        while (it.hasNext()) {
            if (it.next().getId().equals(alvo)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public String getNome() {
        return nome;
    }

    public List<ItemCardapio> getItens() {
        return Collections.unmodifiableList(new ArrayList<>(itens));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SecaoCardapio outra)) {
            return false;
        }
        return nome.equalsIgnoreCase(outra.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome.toLowerCase());
    }

    @Override
    public String toString() {
        return "Seção: " + nome + " (" + itens.size() + " itens)";
    }
}
