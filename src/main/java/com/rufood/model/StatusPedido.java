/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

/**
 * Estados estritos do ciclo de vida de um pedido no RUFood:
 * AGUARDANDO_ACEITE -> EM_PREPARO -> EM_ENTREGA -> ENTREGUE, ou AGUARDANDO_ACEITE -> RECUSADO.
 */
// TODO: Substituir pela implementação real do [Membro responsável / DOM-06] na integração
public enum StatusPedido {

    AGUARDANDO_ACEITE,
    EM_PREPARO,
    EM_ENTREGA,
    ENTREGUE,
    RECUSADO;

    public boolean podeTransicionarPara(StatusPedido destino) {
        if (destino == null) {
            return false;
        }
        return switch (this) {
            case AGUARDANDO_ACEITE -> destino == EM_PREPARO || destino == RECUSADO;
            case EM_PREPARO -> destino == EM_ENTREGA;
            case EM_ENTREGA -> destino == ENTREGUE;
            case ENTREGUE, RECUSADO -> false;
        };
    }

    public boolean estaEmAndamento() {
        return this == AGUARDANDO_ACEITE || this == EM_PREPARO || this == EM_ENTREGA;
    }
}
