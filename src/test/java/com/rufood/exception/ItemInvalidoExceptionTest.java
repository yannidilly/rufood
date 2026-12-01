package com.rufood.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// O lançamento da exceção pelo Pedido.addItem depende de DOM-04 (ver PedidoTest).
// A superclasse não é verificada porque muda de RuntimeException para Exception na DOM-06.
class ItemInvalidoExceptionTest {
    @Test
    void deveTerMensagemPadrao() {
        assertEquals("Esse produto não está disponível para esse restaurante",
                new ItemInvalidoException().getMessage());
    }
}
