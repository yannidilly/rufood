package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;

class MotoboyTest {

    private Motoboy motoboy;

    @BeforeEach
    void setUp() throws ValidacaoException {
        motoboy = new Motoboy(80, "Beto", "beto@rufood.com", "123", new Endereco(1, 1), "11144477735",
                5.0, 10, false);
    }

    @Test
    void deveAtualizarAsPreferenciasValidas() throws ValidacaoException {
        motoboy.atualizarPreferencias(true, 7.5, 4);

        assertTrue(motoboy.isDisponivel());
        assertEquals(7.5, motoboy.getFreteMinimo());
        assertEquals(4, motoboy.getVolumeMaximo());
    }

    @Test
    void deveAceitarFreteMinimoZero() throws ValidacaoException {
        motoboy.atualizarPreferencias(true, 0, 3);

        assertEquals(0, motoboy.getFreteMinimo());
    }

    @Test
    void deveRecusarFreteMinimoNegativoOuInvalidoSemAlterarNada() {
        assertThrows(ValidacaoException.class, () -> motoboy.atualizarPreferencias(true, -1, 4));
        assertThrows(ValidacaoException.class, () -> motoboy.atualizarPreferencias(true, Double.NaN, 4));
        assertThrows(ValidacaoException.class, () -> motoboy.setFreteMinimo(-0.01));

        assertFalse(motoboy.isDisponivel());
        assertEquals(5.0, motoboy.getFreteMinimo());
        assertEquals(10, motoboy.getVolumeMaximo());
    }

    @Test
    void deveRecusarVolumeMaximoZeroOuNegativoSemAlterarNada() {
        assertThrows(ValidacaoException.class, () -> motoboy.atualizarPreferencias(true, 8.0, 0));
        assertThrows(ValidacaoException.class, () -> motoboy.atualizarPreferencias(true, 8.0, -3));
        assertThrows(ValidacaoException.class, () -> motoboy.setVolumeMaximo(0));

        // frete válido e volume inválido: nenhum dos dois valores pode ter sido alterado
        assertFalse(motoboy.isDisponivel());
        assertEquals(5.0, motoboy.getFreteMinimo());
        assertEquals(10, motoboy.getVolumeMaximo());
    }
}
