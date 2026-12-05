package com.rufood.model;

import com.rufood.exception.CupomInvalidoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

// Cupom que abate um valor fixo em reais 
public class CupomFixo extends Cupom {

    private final BigDecimal valor; //Ta encapsulado 

    public CupomFixo(String codigo, String restauranteId, LocalDate validade, BigDecimal valor)
            throws CupomInvalidoException {
        super(codigo, restauranteId, validade);
        if (valor == null || valor.signum() <= 0) {
            throw new CupomInvalidoException("O valor do desconto deve ser positivo.");
        }
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    //O desconto é o valor fixo, limitado ao subtotal sempre ficando positivo
    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        return valor.min(subtotal);
    }

    @Override
    public String getTipo() {
        return "FIXO";
    }

    @Override
    public BigDecimal getValor() {
        return valor;
    }//Retorna o valor já com o desconto

    @Override
    public String toString() {
        return getCodigo() + " - R$ " + valor + " de desconto (até " + getValidade() + ")";
    } //Mostra o código do cupom, o valor que subtrai do pedido e a validade
}