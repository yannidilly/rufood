/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.service;

import com.rufood.exception.RemocaoContaException;
import com.rufood.model.Usuario;

/**
 * Contrato de verificação de integridade referencial antes da exclusão de uma conta de usuário.
 * Permite desacoplar {@link ContaService} do módulo de pedidos enquanto outros membros implementam Pedidos.
 */
// TODO: Integrar com [Membro responsável / DOM-05 e DOM-06] conectando ao repositório/serviço real de Pedidos
@FunctionalInterface
public interface VerificadorIntegridadeConta {

    void validarPermissaoRemocao(Usuario usuario) throws RemocaoContaException;

    static VerificadorIntegridadeConta semRestricoes() {
        return usuario -> {
            // TODO: Substituir pela implementação real do [Membro responsável / DOM-05] quando integrada no Main
        };
    }
}
