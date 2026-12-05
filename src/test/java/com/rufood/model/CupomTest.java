package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.rufood.exception.CupomInvalidoException;

class CupomTest {

    @Test
    void deveCalcularDescontoFixoLimitadoAoSubtotal() throws CupomInvalidoException {
        LocalDate hoje = LocalDate.of(2026, 12, 4);
        Cupom cupom = new CupomFixo(" ru10 ", "1", hoje.plusDays(3), new BigDecimal("10.00"));

        assertEquals("RU10", cupom.getCodigo());
        assertEquals(new BigDecimal("10.00"), cupom.aplicar("1", new BigDecimal("25.00"), hoje));
        assertEquals(new BigDecimal("5.00"), cupom.aplicar("1", new BigDecimal("5.00"), hoje));
    }

    @Test
    void deveCalcularDescontoPercentual() throws CupomInvalidoException {
        LocalDate hoje = LocalDate.of(2026, 12, 4);
        Cupom cupom = new CupomPercentual("vip20", "1", hoje, new BigDecimal("20"));

        assertTrue(cupom.estaVigente(hoje));
        assertEquals(new BigDecimal("15.00"), cupom.aplicar("1", new BigDecimal("75.00"), hoje));
    }

    @Test
    void deveRejeitarCupomDeOutroRestauranteOuVencido() throws CupomInvalidoException {
        LocalDate hoje = LocalDate.of(2026, 12, 4);
        Cupom cupom = new CupomFixo("PROMO", "1", hoje.minusDays(1), new BigDecimal("5.00"));

        assertFalse(cupom.estaVigente(hoje));
        assertThrows(CupomInvalidoException.class, () -> cupom.aplicar("2", new BigDecimal("30.00"), hoje));
        assertThrows(CupomInvalidoException.class, () -> cupom.aplicar("1", new BigDecimal("30.00"), hoje));
    }

    @Test
    void deveValidarParametrosDeCriacaoDoCupom() {
        LocalDate amanha = LocalDate.now().plusDays(1);

        assertThrows(CupomInvalidoException.class, () -> new CupomFixo("", "1", amanha, BigDecimal.TEN));
        assertThrows(CupomInvalidoException.class, () -> new CupomFixo("OK", "", amanha, BigDecimal.TEN));
        assertThrows(CupomInvalidoException.class, () -> new CupomFixo("OK", "1", null, BigDecimal.TEN));
        assertThrows(CupomInvalidoException.class, () -> new CupomFixo("OK", "1", amanha, BigDecimal.ZERO));
        assertThrows(CupomInvalidoException.class,
                () -> new CupomPercentual("OK", "1", amanha, new BigDecimal("101")));
    }
}
