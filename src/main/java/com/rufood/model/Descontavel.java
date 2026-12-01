/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import java.math.BigDecimal;

/**
 * Contrato polimórfico para estratégias de cálculo de desconto sobre um subtotal.
 */
// TODO: Substituir pela implementação real do [Marcos / DOM-07] na integração
public interface Descontavel {

    BigDecimal calcularDesconto(BigDecimal subtotal);
}
