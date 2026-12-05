package com.rufood.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SituacaoPedidoExceptionsTest {
    @Test
    void avancoStatusNegadoDeveUsarAMensagemRecebida() {
        assertEquals("mensagem qualquer", new AvancoStatusNegadoException("mensagem qualquer").getMessage());
    }

    @Test
    void pedidoFinalizadoDeveTerMensagemPadrao() {
        assertEquals("Não é permitido avançar um pedido já finalizado",
                new PedidoFinalizadoException().getMessage());
    }

    @Test
    void recusaDoPedidoNegadaDeveTerMensagemPadrao() {
        assertEquals("Só é possível recusar um pedido com o status 'Aguardando aceite'",
                new RecusaDoPedidoNegadaException().getMessage());
    }
}
