/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.util.ValidadorUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Cupom de desconto em valor monetário fixo (limitado ao subtotal do pedido).
 */
// TODO: Substituir pela implementação real do [Marcos / DOM-07] na integração
public class CupomFixo extends Cupom {

    private final BigDecimal valor;

    public CupomFixo(String codigo, String restauranteId, LocalDate validade, BigDecimal valor)
            throws CupomInvalidoException {
        super(codigo, restauranteId, validade);
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CupomInvalidoException("O valor do desconto fixo deve ser positivo.");
        }
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        BigDecimal base = ValidadorUtil.validarValorPositivo(subtotal, "Subtotal");
        return valor.min(base).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTipo() {
        return "FIXO";
    }

    @Override
    public BigDecimal getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return getCodigo() + " - R$ " + valor + " de desconto (válido até " + getValidade() + ")";
    }
}
