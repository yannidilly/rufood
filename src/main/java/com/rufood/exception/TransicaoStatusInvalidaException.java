/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.exception;

/**
 * Exceção verificada lançada quando uma transição de status de pedido viola o fluxo permitido.
 */
// TODO: Substituir pela implementação real do [Membro responsável / DOM-06] na integração
public class TransicaoStatusInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public TransicaoStatusInvalidaException(String mensagem) {
        super(mensagem);
    }
}
