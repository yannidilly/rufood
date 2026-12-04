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
