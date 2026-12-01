/*
 * Autores: Seu Nome (matrícula), Colega (matrícula)
 */
package com.rufood.model;

import com.rufood.exception.CupomInvalidoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;


public class CupomPercentual extends Cupom {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final BigDecimal percentual;

    public CupomPercentual(String codigo, String restauranteId, LocalDate validade,
                           BigDecimal percentual) throws CupomInvalidoException {
        super(codigo, restauranteId, validade);
        if (percentual == null || percentual.signum() <= 0 || percentual.compareTo(CEM) > 0) {
            throw new CupomInvalidoException("O percentual deve estar entre 0 (exclusivo) e 100.");
        } // O percentual deve ser maior que 0 e menor ou igual a 100, caso contrário lança uma exceção
        this.percentual = percentual;
    }

    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        return subtotal.multiply(percentual).divide(CEM, 2, RoundingMode.HALF_UP);
    }// O desconto é calculado multiplicando o subtotal pelo percentual e dividindo por 100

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
                + "% de desconto (até " + getValidade() + ")";
    }
}