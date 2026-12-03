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
