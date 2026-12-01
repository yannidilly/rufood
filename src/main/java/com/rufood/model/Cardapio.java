/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Representa o cardápio completo de um Restaurante, organizado em seções e com destaque opcional de prato do dia.
 */
// TODO: Substituir pela implementação real do [Membro responsável / DOM-04] na integração
public class Cardapio {

    private final List<SecaoCardapio> secoes = new ArrayList<>();
    private ItemCardapio pratoDoDia;

    public void adicionarSecao(SecaoCardapio secao) {
        if (secao == null) {
            throw new IllegalArgumentException("A seção do cardápio não pode ser nula.");
        }
        if (!secoes.contains(secao)) {
            secoes.add(secao);
        }
    }

    public boolean removerSecao(String nomeSecao) {
        if (nomeSecao == null) {
            return false;
        }
        String alvo = nomeSecao.trim();
        Iterator<SecaoCardapio> it = secoes.iterator();
        while (it.hasNext()) {
            if (it.next().getNome().equalsIgnoreCase(alvo)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public void definirPratoDoDia(ItemCardapio item) {
        if (item == null) {
            throw new IllegalArgumentException("O item para prato do dia não pode ser nulo.");
        }
        if (this.pratoDoDia != null) {
            this.pratoDoDia.marcarComoPratoDoDia(false);
        }
        item.marcarComoPratoDoDia(true);
        this.pratoDoDia = item;
    }

    public void limparPratoDoDia() {
        if (this.pratoDoDia != null) {
            this.pratoDoDia.marcarComoPratoDoDia(false);
            this.pratoDoDia = null;
        }
    }

    public List<SecaoCardapio> getSecoes() {
        return Collections.unmodifiableList(new ArrayList<>(secoes));
    }

    public Optional<ItemCardapio> getPratoDoDia() {
        return Optional.ofNullable(pratoDoDia);
    }

    public List<ItemCardapio> listarItensDisponiveis() {
        List<ItemCardapio> disponiveis = new ArrayList<>();
        for (SecaoCardapio secao : secoes) {
            for (ItemCardapio item : secao.getItens()) {
                if (item.isDisponivel()) {
                    disponiveis.add(item);
                }
            }
        }
        return Collections.unmodifiableList(disponiveis);
    }

    @Override
    public String toString() {
        return "Cardápio (" + secoes.size() + " seções"
                + (pratoDoDia != null ? ", Prato do dia: " + pratoDoDia.getNome() : "") + ")";
    }
}
