/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.exception;

/**
 * Exceção verificada lançada quando um cupom de desconto é inexistente, expirado
 * ou não pertence ao restaurante do pedido.
 */
// TODO: Substituir pela implementação real do [Marcos / DOM-07] na integração
public class CupomInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public CupomInvalidoException(String mensagem) {
        super(mensagem);
    }
}
