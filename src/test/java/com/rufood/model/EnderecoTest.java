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

class EnderecoTest {
    private static final double TOLERANCIA = 0.0001;

    @Test
    void deveCalcularDistanciaEntreDoisEnderecos() {
        Endereco origem = new Endereco(2, 3);
        Endereco destino = new Endereco(5, 1);

        assertEquals(5.0, Endereco.calculaDistanciaEmKm(origem, destino), TOLERANCIA);
    }

    @Test
    void distanciaDeveSerAMesmaNaIdaENaVolta() {
        Endereco origem = new Endereco(2, 3);
        Endereco destino = new Endereco(5, 1);

        assertEquals(5.0, Endereco.calculaDistanciaEmKm(destino, origem), TOLERANCIA);
    }

    @Test
    void distanciaDeveSerZeroNoMesmoEndereco() {
        Endereco origem = new Endereco(2, 3);
        Endereco destino = new Endereco(2, 3);

        assertEquals(0.0, Endereco.calculaDistanciaEmKm(origem, destino), TOLERANCIA);
    }

    @Test
    void deveCalcularDistanciaQuandoSoXMuda() {
        Endereco origem = new Endereco(1, 4);
        Endereco destino = new Endereco(8, 4);

        assertEquals(7.0, Endereco.calculaDistanciaEmKm(origem, destino), TOLERANCIA);
    }

    @Test
    void deveCalcularDistanciaQuandoSoYMuda() {
        Endereco origem = new Endereco(1, 4);
        Endereco destino = new Endereco(1, 10);

        assertEquals(6.0, Endereco.calculaDistanciaEmKm(origem, destino), TOLERANCIA);
    }

    @Test
    void deveCalcularDistanciaComCoordenadasNegativas() {
        Endereco origem = new Endereco(-2, -3);
        Endereco destino = new Endereco(1, 1);

        assertEquals(7.0, Endereco.calculaDistanciaEmKm(origem, destino), TOLERANCIA);
    }

    @Test
    void deveCalcularDistanciaComCoordenadasDecimais() {
        Endereco origem = new Endereco(0.5, 1.2);
        Endereco destino = new Endereco(2.0, 0.2);

        assertEquals(2.5, Endereco.calculaDistanciaEmKm(origem, destino), TOLERANCIA);
    }
}
