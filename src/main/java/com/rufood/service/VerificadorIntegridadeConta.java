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
package com.rufood.service;

import java.util.function.Predicate;

import com.rufood.exception.RemocaoContaException;
import com.rufood.model.Usuario;

/**
 * Contrato de verificação de integridade referencial antes da exclusão de uma conta de usuário (CON-04).
 * Permite desacoplar {@link ContaService} do módulo de pedidos enquanto {@code DOM-05}/{@code DOM-06}
 * não são integrados na {@code main}.
 */
// TODO [PLACEHOLDER - Aguardando DOM-06]: conectar à consulta real de pedidos em andamento quando SituacaoPedido e repositório de pedidos estiverem na main
@FunctionalInterface
public interface VerificadorIntegridadeConta {

    void validarPermissaoRemocao(Usuario usuario) throws RemocaoContaException;

    /**
     * Placeholder padrão usado quando o módulo de pedidos em andamento ainda não foi conectado.
     */
    static VerificadorIntegridadeConta semRestricoes() {
        return usuario -> {
            // TODO [PLACEHOLDER - Aguardando DOM-06]: substituir pela verificação real contra SituacaoPedido e repositório de pedidos
        };
    }

    /**
     * Cria um verificador que bloqueia a remoção da conta sempre que o usuário possuir pedidos em andamento.
     */
    static VerificadorIntegridadeConta bloqueandoPedidosEmAndamento(Predicate<Usuario> possuiPedidosEmAndamento) {
        return usuario -> {
            if (usuario == null) {
                throw new RemocaoContaException("Não é possível verificar a remoção de um usuário nulo.");
            }
            if (possuiPedidosEmAndamento != null && possuiPedidosEmAndamento.test(usuario)) {
                throw new RemocaoContaException(
                        "Não é possível remover a conta (" + usuario.descreverPerfil()
                                + ") enquanto houver pedidos em andamento.");
            }
        };
    }
}
