/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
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
