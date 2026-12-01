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
 * Cupom de desconto percentual sobre o subtotal dos itens do pedido.
 */
// TODO: Substituir pela implementação real do [Marcos / DOM-07] na integração
public class CupomPercentual extends Cupom {

    private static final BigDecimal CEM = new BigDecimal("100");

    private final BigDecimal percentual;

    public CupomPercentual(String codigo, String restauranteId, LocalDate validade,
                           BigDecimal percentual) throws CupomInvalidoException {
        super(codigo, restauranteId, validade);
        if (percentual == null
                || percentual.compareTo(BigDecimal.ZERO) <= 0
                || percentual.compareTo(CEM) > 0) {
            throw new CupomInvalidoException(
                    "O percentual de desconto deve ser maior que 0 e menor ou igual a 100.");
        }
        this.percentual = percentual;
    }

    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        BigDecimal base = ValidadorUtil.validarValorPositivo(subtotal, "Subtotal");
        return base.multiply(percentual).divide(CEM, 2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTipo() {
        return "PERCENTUAL";
    }

    @Override
    public BigDecimal getValor() {
        return percentual;
    }

    @Override
    public String toString() {
        return getCodigo() + " - " + percentual.stripTrailingZeros().toPlainString()
                + "% de desconto (válido até " + getValidade() + ")";
    }
}
