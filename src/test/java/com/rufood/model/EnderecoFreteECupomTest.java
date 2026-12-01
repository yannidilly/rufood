/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.DadosInvalidosException;
import com.rufood.service.CupomService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes automatizados (QUA-01) para distância de Manhattan e frete com BigDecimal (Cenário 2)
 * e regras de negócio de cupons fixos e percentuais (Cenário 4).
 */
class EnderecoFreteECupomTest {

    @Test
    @DisplayName("Deve calcular distância de Manhattan = 5 km e frete = R$ 12,50 no exemplo oficial do edital")
    void deveCalcularDistanciaEFreteExemploDoEdital() throws DadosInvalidosException {
        Endereco enderecoRestaurante = new Endereco("Campus UFJF", "1", "Martelos", 2, 3);
        Endereco enderecoEntrega = new Endereco("Rua São Mateus", "200", "São Mateus", 5, 1);

        int distancia = enderecoRestaurante.calcularDistanciaManhattan(enderecoEntrega);
        BigDecimal frete = enderecoRestaurante.calcularFrete(enderecoEntrega);

        assertEquals(5, distancia);
        assertEquals(0, frete.compareTo(new BigDecimal("12.50")));
    }

    @Test
    @DisplayName("Deve calcular taxa mínima R$ 5,00 quando distância for zero e suportar coordenadas negativas")
    void deveCalcularFreteDistanciaZeroECoordenadasNegativas() throws DadosInvalidosException {
        Endereco origem = new Endereco("Praça Central", "10", "Centro", -2, 4);
        Endereco mesmoPonto = new Endereco("Praça Central", "12", "Centro", -2, 4);
        Endereco extremo = new Endereco("Bairro Sul", "88", "Sul", 3, -1);

        assertEquals(0, origem.calcularDistanciaManhattan(mesmoPonto));
        assertEquals(0, origem.calcularFrete(mesmoPonto).compareTo(new BigDecimal("5.00")));

        assertEquals(10, origem.calcularDistanciaManhattan(extremo));
        assertEquals(0, origem.calcularFrete(extremo).compareTo(new BigDecimal("20.00")));
    }

    @Test
    @DisplayName("Deve aplicar cupom fixo e percentual dentro da validade para o restaurante emissor")
    void deveAplicarCuponsFixoEPercentualCorretamente() throws CupomInvalidoException {
        LocalDate hoje = LocalDate.of(2026, 12, 1);
        CupomService cupomService = new CupomService();

        Cupom cupomFixo = cupomService.criarCupomFixo(
                "REST-01", "ru10", hoje.plusDays(5), new BigDecimal("10.00"));
        Cupom cupomPercentual = cupomService.criarCupomPercentual(
                "REST-01", "ru15pct", hoje, new BigDecimal("15"));

        BigDecimal descontoFixo = cupomFixo.aplicar("REST-01", new BigDecimal("45.00"), hoje);
        BigDecimal descontoLimitadoAoSubtotal = cupomFixo.aplicar("REST-01", new BigDecimal("7.50"), hoje);
        BigDecimal descontoPercentual = cupomPercentual.aplicar("REST-01", new BigDecimal("60.00"), hoje);

        assertEquals(0, descontoFixo.compareTo(new BigDecimal("10.00")));
        assertEquals(0, descontoLimitadoAoSubtotal.compareTo(new BigDecimal("7.50")));
        assertEquals(0, descontoPercentual.compareTo(new BigDecimal("9.00")));
    }

    @Test
    @DisplayName("Deve rejeitar cupom vencido e cupom pertencente a outro restaurante")
    void deveRejeitarCupomVencidoOuDeOutroRestaurante() throws CupomInvalidoException {
        LocalDate hoje = LocalDate.of(2026, 12, 1);
        Cupom cupom = new CupomFixo("PROMO20", "REST-01", hoje.minusDays(1), new BigDecimal("20.00"));
        Cupom cupomVigenteRest01 = new CupomPercentual(
                "VIP10", "REST-01", hoje.plusDays(10), new BigDecimal("10"));

        CupomInvalidoException erroVencido = assertThrows(
                CupomInvalidoException.class,
                () -> cupom.aplicar("REST-01", new BigDecimal("50.00"), hoje));
        assertTrue(erroVencido.getMessage().contains("vencido"));

        CupomInvalidoException erroOutroRestaurante = assertThrows(
                CupomInvalidoException.class,
                () -> cupomVigenteRest01.aplicar("REST-02", new BigDecimal("50.00"), hoje));
        assertTrue(erroOutroRestaurante.getMessage().contains("restaurante"));
    }
}
