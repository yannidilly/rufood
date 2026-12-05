package com.rufood.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class QuantidadeNegativaExceptionTest {
    @Test
    void deveIncluirOCampoNaMensagem() {
        assertEquals("Não é permitido o cadastro de uma quantidade negativa em quantidade",
                new QuantidadeNegativaException("quantidade").getMessage());
    }
}
