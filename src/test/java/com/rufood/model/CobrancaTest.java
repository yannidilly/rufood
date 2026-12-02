package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CobrancaTest {
    private static final double TOLERANCIA = 0.0001;

    @Test
    void deveCalcularFreteParaCincoKm() {
        Endereco origem = new Endereco(2, 3);
        Endereco destino = new Endereco(5, 1);

        assertEquals(12.50, Cobranca.calculaFrete(origem, destino), TOLERANCIA);
    }

    @Test
    void freteDeveSerOMesmoNaIdaENaVolta() {
        Endereco origem = new Endereco(2, 3);
        Endereco destino = new Endereco(5, 1);

        assertEquals(12.50, Cobranca.calculaFrete(destino, origem), TOLERANCIA);
    }

    @Test
    void deveCobrarApenasATaxaFixaNoMesmoEndereco() {
        Endereco origem = new Endereco(2, 3);
        Endereco destino = new Endereco(2, 3);

        assertEquals(5.00, Cobranca.calculaFrete(origem, destino), TOLERANCIA);
    }

    @Test
    void deveCalcularFreteParaUmKm() {
        Endereco origem = new Endereco(0, 0);
        Endereco destino = new Endereco(1, 0);

        assertEquals(6.50, Cobranca.calculaFrete(origem, destino), TOLERANCIA);
    }

    @Test
    void deveCalcularFreteComDistanciaDecimal() {
        Endereco origem = new Endereco(0, 0);
        Endereco destino = new Endereco(1.5, 1);

        assertEquals(8.75, Cobranca.calculaFrete(origem, destino), TOLERANCIA);
    }
}
