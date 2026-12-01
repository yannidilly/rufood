/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.exception.DadosInvalidosException;
import com.rufood.util.ValidadorUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Representa um item do cardápio de um restaurante, com preço positivo em {@link BigDecimal},
 * indicador de disponibilidade e destaque como prato do dia.
 */
// TODO: Substituir pela implementação real do [Membro responsável / DOM-04] na integração
public class ItemCardapio implements Identificavel {

    private final String id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private boolean disponivel;
    private boolean pratoDoDia;

    public ItemCardapio(String id, String nome, String descricao, BigDecimal preco)
            throws DadosInvalidosException {
        this(id, nome, descricao, preco, true, false);
    }

    public ItemCardapio(String id, String nome, String descricao, BigDecimal preco,
                        boolean disponivel, boolean pratoDoDia) throws DadosInvalidosException {
        this.id = ValidadorUtil.validarTextoObrigatorio(id, "ID do item");
        this.nome = ValidadorUtil.validarNome(nome);
        this.descricao = (descricao == null) ? "" : descricao.trim();
        this.preco = ValidadorUtil.validarValorPositivo(preco, "Preço do item")
                .setScale(2, RoundingMode.HALF_UP);
        this.disponivel = disponivel;
        this.pratoDoDia = pratoDoDia;
    }

    public void alterarPreco(BigDecimal novoPreco) {
        this.preco = ValidadorUtil.validarValorPositivo(novoPreco, "Novo preço do item")
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void alterarDisponibilidade(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public void marcarComoPratoDoDia(boolean ativo) {
        this.pratoDoDia = ativo;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public boolean isPratoDoDia() {
        return pratoDoDia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ItemCardapio outro)) {
            return false;
        }
        return id.equals(outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nome + " - R$ " + preco
                + (pratoDoDia ? " [PRATO DO DIA]" : "")
                + (disponivel ? "" : " [INDISPONÍVEL]");
    }
}
