/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.util.ValidadorUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe abstrata de cupom promocional vinculado a um Restaurante emissor e com validade.
 */
// TODO: Substituir pela implementação real do [Marcos / DOM-07] na integração
public abstract class Cupom implements Descontavel {

    private final String codigo;
    private final String restauranteId;
    private final LocalDate validade;

    protected Cupom(String codigo, String restauranteId, LocalDate validade)
            throws CupomInvalidoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new CupomInvalidoException("O código do cupom é obrigatório.");
        }
        if (restauranteId == null || restauranteId.trim().isEmpty()) {
            throw new CupomInvalidoException("O restaurante emissor do cupom é obrigatório.");
        }
        if (validade == null) {
            throw new CupomInvalidoException("A data de validade do cupom é obrigatória.");
        }
        this.codigo = normalizarCodigo(codigo);
        this.restauranteId = restauranteId.trim();
        this.validade = validade;
    }

    public static String normalizarCodigo(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("O código para normalização não pode ser nulo.");
        }
        return codigo.trim().toUpperCase();
    }

    public abstract String getTipo();

    public abstract BigDecimal getValor();

    public boolean estaVigente(LocalDate dataReferencia) {
        if (dataReferencia == null) {
            throw new IllegalArgumentException("A data de referência não pode ser nula.");
        }
        return !dataReferencia.isAfter(validade);
    }

    public boolean pertenceAoRestaurante(String idRestaurante) {
        if (idRestaurante == null) {
            return false;
        }
        return restauranteId.equals(idRestaurante.trim());
    }

    public final BigDecimal aplicar(String idRestaurante, BigDecimal subtotal, LocalDate dataReferencia)
            throws CupomInvalidoException {
        ValidadorUtil.validarValorPositivo(subtotal, "Subtotal do pedido");
        if (!pertenceAoRestaurante(idRestaurante)) {
            throw new CupomInvalidoException(
                    "O cupom " + codigo + " não pertence a este restaurante.");
        }
        if (!estaVigente(dataReferencia)) {
            throw new CupomInvalidoException("O cupom " + codigo + " está vencido.");
        }
        return calcularDesconto(subtotal);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getRestauranteId() {
        return restauranteId;
    }

    public LocalDate getValidade() {
        return validade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cupom outro)) {
            return false;
        }
        return codigo.equals(outro.codigo) && restauranteId.equals(outro.restauranteId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, restauranteId);
    }
}
