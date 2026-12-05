package com.rufood.model;

import java.math.BigDecimal;

public interface Descontavel {
    BigDecimal calcularDesconto(BigDecimal subtotal);
}
// é uma interfacie pois ela define um contrato de se é ou não aplicado um desconto