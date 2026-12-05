package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import com.rufood.exception.ValidacaoException;

import com.rufood.exception.ValidacaoException;

import com.rufood.exception.ValidacaoException;

class AvaliacaoTest {

    @Test
    void deveGuardarOsDadosInformados() throws ValidacaoException {
        Avaliacao avaliacao = new Avaliacao(5, "Muito bom", 1, 2, 3);

        assertEquals(5, avaliacao.getNota());
        assertEquals("Muito bom", avaliacao.getComentario());
        assertEquals(1, avaliacao.getPedidoId());
        assertEquals(2, avaliacao.getClienteId());
        assertEquals(3, avaliacao.getAvaliadoId());
    }
}
